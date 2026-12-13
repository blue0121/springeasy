package io.jutil.springeasy.spring.mq;

import io.jutil.springeasy.core.mq.Consumer;
import io.jutil.springeasy.core.mq.ConsumerListener;
import io.jutil.springeasy.core.mq.ConsumerTopic;
import io.jutil.springeasy.core.scheduler.FixedDelayScheduler;
import io.jutil.springeasy.core.util.DateUtil;
import io.jutil.springeasy.spring.config.mq.DbMqProperties;
import io.jutil.springeasy.spring.mq.entity.Subscription;
import io.jutil.springeasy.spring.mq.service.MessageService;
import lombok.extern.slf4j.Slf4j;
import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;

import java.time.LocalDateTime;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import java.util.Queue;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

/**
 * @author Jin Zheng
 * @since 2026-08-16
 */
@Slf4j
public class DbConsumer implements Consumer, Runnable {
	private final DbMqProperties prop;
	private final MessageService messageService;

	private final ScheduledExecutorService scheduler;
	private final FixedDelayScheduler fixedDelayScheduler;
	private final DbRenewScheduler dbRenewScheduler;
	private final DbConsumerExecutor dbConsumerExecutor;

	private final Map<ConsumerTopic, SpringConsumerListener> listenerMap = new ConcurrentHashMap<>();

	public DbConsumer(DbMqProperties prop, MessageService messageService) {
		this.prop = prop;
		this.messageService = messageService;
		this.scheduler = Executors.newScheduledThreadPool(2);
		this.fixedDelayScheduler = new FixedDelayScheduler(scheduler, this,
				prop.getPullDurationSec(), prop.getPullDurationSec(), TimeUnit.SECONDS);
		this.dbRenewScheduler = new DbRenewScheduler(scheduler, messageService,
				prop.getKeepAliveSec(), prop.getExpireSec());
		this.dbConsumerExecutor = new DbConsumerExecutor(dbRenewScheduler, messageService,
				prop.getPullSize(), prop.getRetryIntervalSec(), prop.getMaxRetryTimes());
	}

	@Override
	public void subscribe(@NonNull ConsumerTopic topic, @NonNull ConsumerListener listener,
	                      @Nullable ExecutorService executor) {
		if (!(listener instanceof SpringConsumerListener springListener)) {
			throw new IllegalArgumentException("Listener must implement SpringConsumerListener");
		}
		var value = listenerMap.computeIfAbsent(topic, k -> springListener);
		if (value != listener) {
			throw new IllegalArgumentException(topic + " exists.");
		}
		dbConsumerExecutor.subscribe(topic, value, executor);
		log.info("DbConsumer subscribe topic {}.", topic);
		fixedDelayScheduler.start();
	}

	@Override
	public void unsubscribe(@NonNull ConsumerTopic topic) {
		listenerMap.remove(topic);
		log.info("DbConsumer unsubscribe topic {}.", topic);
		if (!listenerMap.isEmpty()) {
			return;
		}
		fixedDelayScheduler.stop();
	}

	@Override
	public void run() {
		this.purgeMessage();
		var topicList = dbConsumerExecutor.getAvailableTopicList();
		if (topicList == null || topicList.isEmpty()) {
			log.debug("DbConsumer has no available topic list.");
			return;
		}

		Queue<ConsumerTopic> queue = new LinkedList<>(topicList);
		var now = DateUtil.now();
		var startTime = now.minusSeconds(prop.getExpireSec());
		ConsumerTopic topic = null;
		while ((topic = queue.poll()) != null) {
			if (this.consume(topic, startTime, now)) {
				queue.offer(topic);
			}
		}
	}

	private boolean consume(ConsumerTopic topic, LocalDateTime startTime, LocalDateTime endTime) {
		var list = messageService.listSubscription(topic, prop.getPullSize(), startTime, endTime);
		if (list == null || list.isEmpty()) {
			return false;
		}
		List<Subscription> deliverList = new LinkedList<>();
		for (var subscription : list) {
			if (messageService.canDeliver(subscription, endTime)) {
				deliverList.add(subscription);
			}
		}
		if (!deliverList.isEmpty()) {
			dbConsumerExecutor.execute(topic, deliverList);
		}
		return true;
	}

	private void purgeMessage() {
		if (prop.getPurgeDay() <= 0) {
			return;
		}
		messageService.purgeMessage(prop.getPurgeDay());
	}
}
