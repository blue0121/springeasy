package io.jutil.springeasy.core.scheduler;

import io.jutil.springeasy.core.util.WaitUtil;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

/**
 * @author Jin Zheng
 * @since 2026-11-06
 */
@ExtendWith(MockitoExtension.class)
class FixedDelaySchedulerTest {
	@Mock
	Runnable runner;

	ScheduledExecutorService scheduler;
	FixedDelayScheduler fixedDelayScheduler;

	@BeforeEach
	void beforeEach() {
		scheduler = Executors.newScheduledThreadPool(1);
		fixedDelayScheduler = new FixedDelayScheduler(scheduler, runner,
				100, 100, TimeUnit.MILLISECONDS);
	}

	@Test
	void testSchedule() {
		fixedDelayScheduler.start();
		WaitUtil.sleep(150);
		Mockito.verify(runner).run();
		WaitUtil.sleep(200);
		Mockito.verify(runner, Mockito.times(3)).run();
		fixedDelayScheduler.stop();
	}
}
