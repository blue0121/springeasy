package io.jutil.springeasy.spring.mq.entity;

import io.jutil.springeasy.core.util.DateUtil;
import org.junit.jupiter.api.Assertions;

import java.time.LocalDateTime;

/**
 * @author Jin Zheng
 * @since 2026-08-16
 */
public class SubscriptionTest {

	public static Subscription create(long messageId) {
		var now = DateUtil.now();
		return create(messageId, now, now);
	}

	public static Subscription create(long messageId, LocalDateTime expireTime,
	                                  LocalDateTime nextRetryTime) {
		var entity = new Subscription();
		entity.setMessageId(messageId);
		entity.setConsumerGroup("consumerGroup");
		entity.setConsumerId("consumerId");
		entity.setStatus(Status.READY);
		entity.setRetryCount(0);
		entity.setCreateTime(DateUtil.now());
		entity.setExpireTime(expireTime);
		entity.setNextRetryTime(nextRetryTime);
		return entity;
	}

	public static void verify(Subscription entity, long id, long messageId, String consumerGroup,
	                          String consumerId, int status, int retryCount, LocalDateTime createTime,
	                          LocalDateTime expireTime, LocalDateTime nextRetryTime) {
		Assertions.assertNotNull(entity);
		Assertions.assertEquals(id, entity.getId());
		Assertions.assertEquals(messageId, entity.getMessageId());
		Assertions.assertEquals(consumerGroup, entity.getConsumerGroup());
		Assertions.assertEquals(consumerId, entity.getConsumerId());
		Assertions.assertEquals(status, entity.getStatus().getCode());
		Assertions.assertEquals(retryCount, entity.getRetryCount());
		Assertions.assertTrue(DateUtil.equal(createTime, entity.getCreateTime()));
		Assertions.assertTrue(DateUtil.equal(expireTime, entity.getExpireTime()));
		if (nextRetryTime != null) {
			Assertions.assertTrue(DateUtil.equal(nextRetryTime, entity.getNextRetryTime()));
		} else {
			Assertions.assertNull(entity.getNextRetryTime());
		}
	}
}
