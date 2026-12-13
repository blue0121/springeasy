package io.jutil.springeasy.core.scheduler;

import lombok.extern.slf4j.Slf4j;

import java.util.List;

/**
 * @author Jin Zheng
 * @since 2024-03-04
 */
@Slf4j
public abstract class ResourceSchedulerJob implements SchedulerJob {

	@Override
	public final void run(SchedulerContext ctx) {
		var list = this.listResource(ctx.getId());
		if (list == null || list.isEmpty()) {
			return;
		}

		for (var entity : list) {
			this.runResource(ctx, entity);
		}
	}

	private void runResource(SchedulerContext ctx, ResourceEntity entity) {
		var mutex = ctx.getMutexFactory().create(entity.getMutexKey());
		if (!mutex.tryLock()) {
			return;
		}

		try {
			var result = this.handleResource(entity);
			if (result) {
				this.deleteResource(entity);
			}
		} finally {
			mutex.unlock();
		}
	}

	protected abstract boolean handleResource(ResourceEntity entity);

	protected abstract List<ResourceEntity> listResource(String jobId);

	protected abstract void deleteResource(ResourceEntity entity);
}
