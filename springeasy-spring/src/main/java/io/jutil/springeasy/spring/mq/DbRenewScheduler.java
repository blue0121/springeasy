package io.jutil.springeasy.spring.mq;

import io.jutil.springeasy.core.collection.ConcurrentHashSet;
import io.jutil.springeasy.core.scheduler.FixedDelayScheduler;
import io.jutil.springeasy.core.util.DateUtil;
import io.jutil.springeasy.spring.mq.service.MessageService;
import lombok.extern.slf4j.Slf4j;

import java.time.temporal.ChronoUnit;
import java.util.Set;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

/**
 * @author Jin Zheng
 * @since 2026-08-24
 */
@Slf4j
public class DbRenewScheduler implements Runnable {
	private final FixedDelayScheduler fixedDelayScheduler;
	private final MessageService messageService;
	private final int expireSec;

	private final Set<Long> runningIdSet = new ConcurrentHashSet<>();

	public DbRenewScheduler(ScheduledExecutorService scheduler, MessageService messageService,
	                        int keepAliveSec, int expireSec) {
		this.fixedDelayScheduler = new FixedDelayScheduler(scheduler, this, keepAliveSec,
				keepAliveSec, TimeUnit.SECONDS);
		this.messageService = messageService;
		this.expireSec = expireSec;
	}

	public void startRenew(long id) {
		runningIdSet.add(id);
		log.debug("start renew, id: {}", id);
		fixedDelayScheduler.start();
	}

	@Override
	public void run() {
		var expireTime = DateUtil.now(ChronoUnit.SECONDS).plusSeconds(expireSec);
		messageService.renew(runningIdSet, expireTime);
		if (log.isDebugEnabled()) {
			log.debug("DbRenewScheduler renew, idList: {}, expireTime: {}",
					runningIdSet, expireTime);
		}
	}

	public void stopRenew(long id) {
		runningIdSet.remove(id);
		log.debug("stop renew, id: {}", id);
		if (!runningIdSet.isEmpty()) {
			return;
		}
		fixedDelayScheduler.stop();
	}
}
