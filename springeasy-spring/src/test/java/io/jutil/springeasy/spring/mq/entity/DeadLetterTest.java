package io.jutil.springeasy.spring.mq.entity;

import io.jutil.springeasy.core.util.DateUtil;
import org.junit.jupiter.api.Assertions;

import java.time.LocalDateTime;

/**
 * @author Jin Zheng
 * @since 2026-08-16
 */
public class DeadLetterTest {

	public static DeadLetter create() {
		return create(1L, 2L);
	}

	public static DeadLetter create(long messageId, long subscriptionId) {
		var entity = new DeadLetter();
		entity.setMessageId(messageId);
		entity.setSubscriptionId(subscriptionId);
		entity.setTopic("topic");
		entity.setConsumerGroup("consumerGroup");
		entity.setContent("content");
		entity.setCreateTime(DateUtil.now());
		return entity;
	}

	public static void verify(DeadLetter entity, long id, long messageId, long subscriptionId,
	                          String topic, String consumerGroup, String content,
	                          LocalDateTime createTime) {
		Assertions.assertNotNull(entity);
		if (id > 0) {
			Assertions.assertEquals(id, entity.getId());
		}
		if (messageId > 0) {
			Assertions.assertEquals(messageId, entity.getMessageId());
		}
		if (subscriptionId > 0) {
			Assertions.assertEquals(subscriptionId, entity.getSubscriptionId());
		}
		Assertions.assertEquals(topic, entity.getTopic());
		Assertions.assertEquals(consumerGroup, entity.getConsumerGroup());
		Assertions.assertEquals(content, entity.getContent());
		Assertions.assertTrue(DateUtil.equal(createTime, entity.getCreateTime()));
	}
}
