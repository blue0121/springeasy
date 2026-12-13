package io.jutil.springeasy.core.scheduler;

import java.util.concurrent.ExecutorService;

/**
 * @author Jin Zheng
 * @since 2023-08-13
 */
public interface Scheduler {

	void add(String id, String cron, Runnable job);

	void add(String id, String cron, Runnable job, ExecutorService executor);

	void remove(String id);

}
