package io.jutil.springeasy.core.mq;

import io.jutil.springeasy.core.util.DateUtil;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

import java.time.Duration;
import java.time.LocalDateTime;

/**
 * @author Jin Zheng
 * @since 2026-08-16
 */
class ProducerTopicTest {
	final String topicName = "topicName";

	@Test
	void testCreate() {
		var topic = ProducerTopic.create(topicName);
		this.verify(topic, DateUtil.now());
	}

	@Test
	void testCreate2() {
		var topic = ProducerTopic.create(topicName, Duration.ofHours(1));
		this.verify(topic, DateUtil.now().plusHours(1));
	}

	@Test
	void testCreate_failed() {
		Assertions.assertThrows(IllegalArgumentException.class,
				() -> ProducerTopic.create(null));
		Assertions.assertThrows(IllegalArgumentException.class,
				() -> ProducerTopic.create(""));
		Assertions.assertThrows(IllegalArgumentException.class,
				() -> ProducerTopic.create("a".repeat(201)));
		Assertions.assertThrows(NullPointerException.class,
				() -> ProducerTopic.create(topicName, (LocalDateTime) null));
		Assertions.assertThrows(NullPointerException.class,
				() -> ProducerTopic.create(topicName, (Duration) null));
		Assertions.assertThrows(IllegalArgumentException.class,
				() -> ProducerTopic.create(topicName, DateUtil.now().minusMinutes(1)));
	}

	private void verify(ProducerTopic entity, LocalDateTime availableTime) {
		Assertions.assertNotNull(entity);
		Assertions.assertEquals("topicName", entity.getTopic());
		Assertions.assertTrue(DateUtil.equal(availableTime, entity.getAvailableTime()));
	}
}
