package io.jutil.springeasy.spring.mq.service;

import io.jutil.springeasy.core.mq.ConsumerTopic;
import io.jutil.springeasy.core.util.DateUtil;
import io.jutil.springeasy.core.util.OsUtil;
import io.jutil.springeasy.spring.mq.dao.DeadLetterDao;
import io.jutil.springeasy.spring.mq.dao.MessageDao;
import io.jutil.springeasy.spring.mq.dao.SubscriptionDao;
import io.jutil.springeasy.spring.mq.entity.DeadLetter;
import io.jutil.springeasy.spring.mq.entity.Status;
import io.jutil.springeasy.spring.mq.entity.Subscription;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.jspecify.annotations.NonNull;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

/**
 * @author Jin Zheng
 * @since 2026-08-22
 */
@Slf4j
@RequiredArgsConstructor
@Transactional(rollbackFor = Exception.class)
public class MessageService {
	private final MessageDao messageDao;
	private final SubscriptionDao subscriptionDao;
	private final DeadLetterDao deadLetterDao;

	public List<Subscription> listSubscription(ConsumerTopic topic, int pullSize,
	                                           LocalDateTime startTime, LocalDateTime expireTime) {
		var now = DateUtil.now();
		var readyList = this.listReady(topic, pullSize, startTime, expireTime, now);
		if (log.isDebugEnabled()) {
			log.debug("Message ready, topic: {}, size: {}", topic, readyList.size());
		}
		var remain = pullSize - readyList.size();
		if (remain <= 0) {
			return readyList;
		}
		List<Subscription> allList = new ArrayList<>(readyList);
		var inflightList = subscriptionDao.listInFlight(topic, remain, now);
		if (log.isDebugEnabled()) {
			log.debug("Message inflight, topic: {}, size: {}", topic, inflightList.size());
		}
		remain -= inflightList.size();
		allList.addAll(inflightList);
		if (remain <= 0) {
			return allList;
		}
		var failedList = subscriptionDao.listFailed(topic, remain, now);
		if (log.isDebugEnabled()) {
			log.debug("Message failed, topic: {}, size: {}", topic, failedList.size());
		}
		allList.addAll(failedList);
		return allList;
	}

	public boolean canDeliver(@NonNull Subscription subscription, @NonNull LocalDateTime expireTime) {
		if (subscription.getId() <= 0L) {
			return subscriptionDao.insertOne(subscription) > 0;
		}
		return subscriptionDao.canDeliver(subscription.getId(), OsUtil.INSTANCE_ID,
				subscription.getConsumerId(), expireTime);
	}

	public void renew(@NonNull Collection<Long> idList, @NonNull LocalDateTime expireTime) {
		var rs = subscriptionDao.updateExpireTime(idList, OsUtil.INSTANCE_ID, expireTime);
		if (log.isDebugEnabled()) {
			log.debug("renew result: {}, subscriptionId: {}", rs > 0, idList);
		}
	}

	public void makeSucceed(long subscriptionId) {
		var rs = subscriptionDao.finish(subscriptionId, OsUtil.INSTANCE_ID, Status.SUCCEED, null);
		if (log.isDebugEnabled()) {
			log.debug("makeSucceed result: {}, subscriptionId: {}", rs > 0, subscriptionId);
		}
	}

	public void makeFailed(@NonNull Subscription subscription, int retryIntervalSec, int maxRetryTimes) {
		var now = DateUtil.now();
		LocalDateTime nextRetryTime = null;
		if (subscription.getRetryCount() >= maxRetryTimes) {
			nextRetryTime = now.plusYears(10);
			var deadLetter = DeadLetter.from(subscription);
			deadLetter.setCreateTime(now);
			deadLetterDao.insertOne(deadLetter);
		} else {
			nextRetryTime = now.plusSeconds(retryIntervalSec);
		}
		var rs = subscriptionDao.finish(subscription.getId(), OsUtil.INSTANCE_ID, Status.FAILED, nextRetryTime);
		if (log.isDebugEnabled()) {
			log.debug("makeFailed result: {}, subscriptionId: {}", rs > 0, subscription.getId());
		}
	}

	private List<Subscription> listReady(@NonNull ConsumerTopic topic, int size,
	                                     @NonNull LocalDateTime startTime,
	                                     @NonNull LocalDateTime endTime,
	                                     @NonNull LocalDateTime now) {
		var messageList = messageDao.listReady(topic, size, startTime, endTime);
		List<Subscription> subscriptionList = new ArrayList<>();
		for (var message : messageList) {
			var subscription = new Subscription();
			subscription.setMessageId(message.getId());
			subscription.setTopic(topic.getTopic());
			subscription.setConsumerGroup(topic.getGroup());
			subscription.setContent(message.getContent());
			subscription.setConsumerId(OsUtil.INSTANCE_ID);
			subscription.setStatus(Status.INFLIGHT);
			subscription.setCreateTime(now);
			subscription.setExpireTime(endTime);
			subscriptionList.add(subscription);
		}
		return subscriptionList;
	}

	public void purgeMessage(int purgeDay) {
		var purgeTime = DateUtil.now().minusDays(purgeDay);
		int count = messageDao.purge(purgeTime);
		log.info("Message purge, count: {}", count);
	}
}
