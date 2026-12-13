package io.jutil.springeasy.spring.mq;

import io.jutil.springeasy.core.mq.ConsumerTopic;
import io.jutil.springeasy.spring.mq.entity.Subscription;
import io.jutil.springeasy.spring.mq.service.MessageService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.jspecify.annotations.NonNull;

import java.util.concurrent.BlockingQueue;

/**
 * @author Jin Zheng
 * @since 2026-09-06
 */
@Slf4j
@RequiredArgsConstructor
class DbConsumerThread implements Runnable {
	private final DbRenewScheduler dbRenewScheduler;
	private final MessageStatistics statistics;
	private final MessageService messageService;
	private final SpringConsumerListener listener;
	private final BlockingQueue<Subscription> queue;
	private final Subscription subscription;
	private final int retryIntervalSec;
	private final int maxRetryTimes;

	@Override
	public void run() {
		if (subscription != null) {
			this.consumeMessage(subscription);
		} else if (queue != null && !queue.isEmpty()) {
			Subscription m = null;
			while ((m = queue.poll()) != null) {
				this.consumeMessage(m);
			}
		} else {
			log.warn("message or message is empty");
		}
	}

	private void consumeMessage(@NonNull Subscription subscription) {
		var topic = ConsumerTopic.create(subscription.getTopic(), subscription.getConsumerGroup());

		if (log.isDebugEnabled()) {
			log.debug("DbConsumer received, id: {}, topic: {}, group: {}, message: {}",
					listener.getId(), subscription.getTopic(), subscription.getConsumerGroup(),
					subscription.getContent());
		} else {
			log.info("DbConsumer received, id: {}, topic: {}, group: {}",
					listener.getId(), subscription.getTopic(), subscription.getConsumerGroup());
		}

		try {
			listener.onMessage(topic, subscription.getContent());
			messageService.makeSucceed(subscription.getId());
		} catch (Exception e) {
			log.error("DbConsumer error:", e);
			messageService.makeFailed(subscription, retryIntervalSec, maxRetryTimes);
		} finally {
			statistics.decrement();
			dbRenewScheduler.stopRenew(subscription.getId());
		}
	}

}
