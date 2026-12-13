package io.jutil.springeasy.spring.mq;

import io.jutil.springeasy.core.mq.ConsumerTopic;
import io.jutil.springeasy.spring.mq.entity.Subscription;
import io.jutil.springeasy.spring.mq.service.MessageService;
import lombok.extern.slf4j.Slf4j;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.LinkedBlockingQueue;

/**
 * @author Jin Zheng
 * @since 2026-09-06
 */
@Slf4j
public class DbConsumerExecutor {
	private final DbRenewScheduler dbRenewScheduler;
	private final MessageService messageService;
	private final int pullSize;
	private final int retryIntervalSec;
	private final int maxRetryTimes;

	private final Map<ConsumerTopic, BlockingQueue<Subscription>> queueMap = new HashMap<>();
	private final Map<ConsumerTopic, ExecutorService> executorMap = new ConcurrentHashMap<>();
	private final Map<ConsumerTopic, SpringConsumerListener> listenerMap = new ConcurrentHashMap<>();
	private final Map<ConsumerTopic, MessageStatistics> statisticsMap = new ConcurrentHashMap<>();


	public DbConsumerExecutor(DbRenewScheduler dbRenewScheduler, MessageService messageService,
	                          int pullSize, int retryIntervalSec, int maxRetryTimes) {
		this.dbRenewScheduler = dbRenewScheduler;
		this.messageService = messageService;
		this.pullSize = pullSize;
		this.retryIntervalSec = retryIntervalSec;
		this.maxRetryTimes = maxRetryTimes;
	}

	public void subscribe(ConsumerTopic topic, SpringConsumerListener listener, ExecutorService executor) {
		if (executor != null) {
			executorMap.put(topic, executor);
		}
		queueMap.put(topic, new LinkedBlockingQueue<>());
		listenerMap.put(topic, listener);
		statisticsMap.put(topic, MessageStatistics.from(topic));
	}

	public List<ConsumerTopic> getAvailableTopicList() {
		List<ConsumerTopic> availableTopicList = new ArrayList<>();
		for (var entry : statisticsMap.entrySet()) {
			var statistics = entry.getValue();
			if (statistics.getRemainCount() > pullSize) {
				continue;
			}
			availableTopicList.add(entry.getKey());
		}
		return availableTopicList;
	}

	public void execute(ConsumerTopic topic, List<Subscription> subscriptionList) {
		if (subscriptionList == null || subscriptionList.isEmpty()) {
			return;
		}
		var statistics = statisticsMap.get(topic);
		var listener = listenerMap.get(topic);
		var executor = executorMap.get(topic);
		if (executor != null) {
			for (var subscription : subscriptionList) {
				statistics.increment();
				dbRenewScheduler.startRenew(subscription.getId());
				var thread = new DbConsumerThread(dbRenewScheduler, statistics, messageService,
						listener, null, subscription, retryIntervalSec, maxRetryTimes);
				executor.submit(thread);
			}
			return;
		}
		var queue = queueMap.get(topic);
		for (var subscription : subscriptionList) {
			if (queue.offer(subscription)) {
				statistics.increment();
				dbRenewScheduler.startRenew(subscription.getId());
			}
		}
		if (!queue.isEmpty()) {
			var thread = new DbConsumerThread(dbRenewScheduler, statistics, messageService, listener,
					queue, null, retryIntervalSec, maxRetryTimes);
			new Thread(thread).start();
		}
	}

}
