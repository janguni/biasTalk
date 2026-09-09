package com.example.biasTalk.application.service;

import static org.assertj.core.api.Assertions.assertThat;

import com.example.biasTalk.application.service.commandDto.EventEntryCommand;
import com.example.biasTalk.application.service.commandService.EventEntryCommandService;
import java.util.concurrent.BrokenBarrierException;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.CyclicBarrier;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicInteger;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
public class EventEntryCommandServiceTest {

	@InjectMocks
	private EventEntryCommandService eventEntryService;

	@DisplayName("이벤트의 최대 팬 수의 3배 정도의 신청가지만 이벤트 신청으로 저장한다.")
	@Test
	void saveEventApplication() {

		int maxFanCount = 10;
		int passFanCount = maxFanCount * 3;
		int fanCount = 50;
		long eventId = 1L;

		ExecutorService executor = Executors.newFixedThreadPool(fanCount);
		CyclicBarrier barrier = new CyclicBarrier(fanCount);
		CountDownLatch latch = new CountDownLatch(fanCount);

		AtomicInteger successCount = new AtomicInteger();
		AtomicInteger failCount = new AtomicInteger();

		for (int i = 0; i < fanCount; i++) {

			int finalI = i;
			executor.execute(() -> {
				try {
					barrier.await();
				} catch (InterruptedException | BrokenBarrierException e) {
					Thread.currentThread().interrupt();
				}

				EventEntryCommand command = new EventEntryCommand(eventId, (long) (finalI + 1));
				int result = eventEntryService.applyEventEntry(command);

				if (result > 0) {
					successCount.getAndIncrement();
				} else {
					failCount.getAndIncrement();
				}

				latch.countDown();
			});
		}

		try {
			latch.await();
		} catch (InterruptedException e) {
			throw new RuntimeException(e);
		}
		executor.shutdown();

		assertThat(successCount.get()).isEqualTo(passFanCount);
		assertThat(failCount.get()).isEqualTo(fanCount - passFanCount);
	}


}
