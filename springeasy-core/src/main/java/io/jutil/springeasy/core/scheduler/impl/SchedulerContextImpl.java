package io.jutil.springeasy.core.scheduler.impl;

import io.jutil.springeasy.core.mutex.MutexFactory;
import io.jutil.springeasy.core.scheduler.SchedulerContext;
import lombok.Getter;

import java.util.concurrent.ExecutorService;

/**
 * @author Jin Zheng
 * @since 2024-02-21
 */
@Getter
public class SchedulerContextImpl implements SchedulerContext {
	private final String id;
	private final String cron;
	private final ExecutorService executor;
	private final MutexFactory mutexFactory;

	public SchedulerContextImpl(String id, String cron, ExecutorService executor,
	                            MutexFactory mutexFactory) {
		this.id = id;
		this.cron = cron;
		this.executor = executor;
		this.mutexFactory = mutexFactory;
	}

}
