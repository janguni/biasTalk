-- 선착순 좌석 선점 + 신청 내역 스트림 적재
--
-- KEYS[1] : 참여자 Set 키          (예: fan-chat:1001:participants)
-- KEYS[2] : 남은 자리 수 키        (예: fan-chat:1001:remain)
-- KEYS[3] : 신청 내역 스트림 키    (예: fan-chat:1001:entryStream)
-- ARGV[1] : 이메일
-- ARGV[2] : 팬 채팅 ID
-- ARGV[3] : 신청 일시
-- ARGV[4] : 스트림 최대 길이 (근사치)
-- ARGV[5] : 닉네임
--
-- 반환값
--  >=1 : 선점 성공. 값은 입장 순서 (참여자 등록 + 남은 자리 -1 + 스트림 적재 처리됨)
--   0  : 이미 참여한 사용자 (중복)
--  -1  : 선착순 마감
--  -2  : 팬 채팅 정보 없음

-- 1. 팬 채팅 존재 확인
local remain = tonumber(redis.call('GET', KEYS[2]))
if not remain then
    return -2
end

-- 2. 중복 요청 확인
if redis.call('SISMEMBER', KEYS[1], ARGV[1]) == 1 then
    return 0
end

-- 3. 남은 자리 확인
if remain <= 0 then
    return -1
end

-- 4. 참여자 Set에 추가
redis.call('SADD', KEYS[1], ARGV[1])

-- 5. 남은 자리 -1
redis.call('DECR', KEYS[2])

-- 6. 참여자 Set도 remain 키와 같은 시각에 만료되도록 TTL 동기화
local ttl = redis.call('TTL', KEYS[2])
if ttl > 0 then
    redis.call('EXPIRE', KEYS[1], ttl)
end

-- 7. 현재 참여자 수 = 입장 순서
local order = redis.call('SCARD', KEYS[1])

-- 8. 신청 내역을 스트림에 적재 (소비자가 DB에 저장)
redis.call('XADD', KEYS[3], 'MAXLEN', '~', ARGV[4], '*',
    'fanChatId', ARGV[2],
    'email', ARGV[1],
    'nickname', ARGV[5],
    'entryOrder', order,
    'appliedAt', ARGV[3])

return order
