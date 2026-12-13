package io.jutil.springeasy.core.mutex;

import io.jutil.springeasy.core.collection.ConcurrentHashSet;
import io.jutil.springeasy.core.scheduler.FixedDelayScheduler;

import java.util.Set;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.ScheduledThreadPoolExecutor;
import java.util.concurrent.TimeUnit;

/**
 * @author Jin Zheng
 * @since 2025-05-08
 */
public abstract class AbstractRenewScheduler implements RenewScheduler, Runnable {
	protected final ScheduledExecutorService scheduler;
	private final FixedDelayScheduler fixedDelayScheduler;
	protected final int keepAliveSec;
	protected final int expireSec;
	protected final String instanceId;

	protected final Set<String> runningIdSet = new ConcurrentHashSet<>();

	protected AbstractRenewScheduler(String instanceId, int keepAliveSec, int expireSec) {
		this.instanceId = instanceId;
		this.keepAliveSec = keepAliveSec;
		this.expireSec = expireSec;
		this.scheduler = new ScheduledThreadPoolExecutor(1);
		this.fixedDelayScheduler = new FixedDelayScheduler(scheduler, this,
				keepAliveSec, keepAliveSec, TimeUnit.SECONDS);
	}

	@Override
	public void startRenew(String jobId) {
		runningIdSet.add(jobId);
		fixedDelayScheduler.start();
	}

	@Override
	public void stopRenew(String jobId) {
		runningIdSet.remove(jobId);
		fixedDelayScheduler.stop();
	}

	public void shutdown() {
		scheduler.shutdown();
	}

	@Override
	public int getKeepAliveSec() {
		return keepAliveSec;
	}

	@Override
	public int getExpireSec() {
		return expireSec;
	}

	@Override
	public String getInstanceId() {
		return instanceId;
	}
}
