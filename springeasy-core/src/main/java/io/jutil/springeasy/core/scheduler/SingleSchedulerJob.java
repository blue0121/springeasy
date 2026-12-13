package io.jutil.springeasy.core.scheduler;

import lombok.extern.slf4j.Slf4j;

/**
 * @author Jin Zheng
 * @since 2024-02-21
 */
@Slf4j
public abstract class SingleSchedulerJob implements SchedulerJob {

	@Override
	public final void run(SchedulerContext ctx) {
		var mutex = ctx.getMutexFactory().create(ctx.getId());
		if (!mutex.tryLock()) {
			log.warn("Schedule [{}] is running", mutex.getKey());
			return;
		}
		log.info(">> Schedule [{}] start", mutex.getKey());
		try {
			this.runInternal(ctx);
		} finally {
			mutex.unlock();
			log.info("<< Schedule [{}] stop", mutex.getKey());
		}
	}

	protected abstract void runInternal(SchedulerContext ctx);

}
