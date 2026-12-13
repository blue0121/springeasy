package io.jutil.springeasy.core.scheduler;

/**
 * @author Jin Zheng
 * @since 2024-02-21
 */
public interface SchedulerJob {

	void run(SchedulerContext ctx);

}
