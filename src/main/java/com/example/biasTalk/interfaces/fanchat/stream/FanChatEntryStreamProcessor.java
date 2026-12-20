package com.example.biasTalk.interfaces.fanchat.stream;

import com.example.biasTalk.application.service.commandService.FanChatEntrySaveCommandService;
import com.example.biasTalk.application.service.mapper.FanChatEntrySaveCommandMapper;
import com.example.biasTalk.domain.fanchat.model.FanChatEntry;
import com.example.biasTalk.domain.exception.DomainException;
import com.example.biasTalk.repository.fanchat.FanChatRedisKeys;
import java.time.format.DateTimeParseException;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.hibernate.exception.ConstraintViolationException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.redis.connection.stream.RecordId;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Component;

/**
 * 팬 채팅 신청 내역 스트림 메시지 1건 처리
 */
@Component
@RequiredArgsConstructor
@Slf4j
public class FanChatEntryStreamProcessor {

	public static final String GROUP = "fan-chat-entry-saver";

	private final FanChatEntrySaveCommandService fanChatEntrySaveCommandService;
	private final FanChatEntrySaveCommandMapper fanChatEntrySaveCommandMapper;
	private final FanChatEntryDeadLetterPublisher deadLetterPublisher;
	private final StringRedisTemplate redisTemplate;

	/**
	 * 팬 채팅 신청 내역 스트림 메시지 처리
	 * <p>
	 *     팬 채팅 신청 내역 저장
	 * </p>
	 * @param id 스트림 메시지 ID
	 * @param fields 메시지 내용 (fanChatId, email, nickname, entryOrder, appliedAt)
	 * @return 처리(ACK) 완료 여부
	 * <p>true: 성공 또는 재신청이 불가한 경우</p>
	 * <p>false: DB 연결 실패 등으로 인해 재신청이 필요한 경우</p>
	 */
	public boolean process(RecordId id, Map<String, String> fields) {
		try {
			fanChatEntrySaveCommandService.saveEntry(fanChatEntrySaveCommandMapper.toCommand(fields));
		} catch (Exception e) {
			// 동시에 같은 메시지가 처리되어 유니크 제약에 걸린 경우 → 이미 저장된 것이므로 성공 처리
			if (isDuplicateEntry(e)) {
				log.info("streamId={} 이미 저장된 신청 내역 (유니크 제약)", id);
				sendACK(id);
				return true;
			}

			// 팬 채팅 신청 처리가 더이상 불가한 경우 dead letter로 이동
			if (isNonRetryable(e)) {
				log.error("streamId={} 신청 내역 저장 실패 (재처리 불가, dead letter 이동) fanChatId={}, entryOrder={}", id, fields.get("fanChatId"), fields.get("entryOrder"), e);
				deadLetterPublisher.publish(id, fields, e.getMessage());
				return true;
			}

			log.error("streamId={} 신청 내역 저장 실패 (재처리 대상) fanChatId={}, entryOrder={}", id, fields.get("fanChatId"), fields.get("entryOrder"), e);
			return false;
		}

		sendACK(id);
		return true;
	}

	private void sendACK(RecordId id) {
		redisTemplate.opsForStream().acknowledge(FanChatRedisKeys.entryStreamKey(), GROUP, id);
	}

	/**
	 * (fanChatId, email) 유니크 제약 위반인지 판단
	 * <p>DataIntegrityViolationException 은 FK, NOT NULL 위반 등도 포함하므로, 위반한 제약 이름까지 확인한다.</p>
	 * <p>MySQL 은 제약 이름을 "테이블명.제약명" 형태로 줄 수 있어 포함 여부로 비교한다.</p>
	 */
	private boolean isDuplicateEntry(Exception e) {
		if (!(e instanceof DataIntegrityViolationException)) {
			return false;
		}
		for (Throwable t = e; t != null; t = t.getCause()) {
			if (t instanceof ConstraintViolationException cve
				&& cve.getConstraintName() != null
				&& cve.getConstraintName().toLowerCase().contains(FanChatEntry.UK_FAN_CHAT_EMAIL)) {
				return true;
			}
		}
		return false;
	}

	/**
	 * 재처리해도 결과가 같은 실패인지 판단
	 * <p>IllegalArgumentException: 커맨드 생성 시 값 검증 실패, 숫자 변환 실패(NumberFormatException)</p>
	 * <p>DateTimeParseException: appliedAt 형식 오류</p>
	 * <p>DomainException: 없는 팬 채팅 (FAN_CHAT_NOT_FOUND)</p>
	 * <p>DataIntegrityViolationException: 유니크 제약 외의 무결성 위반 (FK, NOT NULL 등)</p>
	 */
	private boolean isNonRetryable(Exception e) {
		return e instanceof IllegalArgumentException
			|| e instanceof DateTimeParseException
			|| e instanceof DomainException
			|| e instanceof DataIntegrityViolationException;
	}
}
