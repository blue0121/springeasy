package io.jutil.springeasy.core.scheduler;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.ScheduledFuture;
import java.util.concurrent.TimeUnit;

/**
 * @author Jin Zheng
 * @since 2026-11-05
 */
@Slf4j
@RequiredArgsConstructor
public class FixedDelayScheduler {
	private final ScheduledExecutorService scheduler;
	private final Runnable runner;
	private final long initial;
	private final long delay;
	private final TimeUnit unit;

	private ScheduledFuture<?> runningFuture;

	public void start() {
		if (runningFuture != null) {
			return;
		}
		synchronized (this) {
			if (runningFuture != null) {
				return;
			}
			runningFuture = scheduler.scheduleWithFixedDelay(runner, initial, delay, unit);
			log.info("FixedDelayScheduler started, initial: {}, delay: {}, unit: {}",
					initial, delay, unit);
		}
	}

	public void stop() {
		if (runningFuture == null) {
			return;
		}
		synchronized (this) {
			if (runningFuture == null) {
				return;
			}
			runningFuture.cancel(false);
			runningFuture = null;
			log.info("FixedDelayScheduler stopped");
		}
	}

}
