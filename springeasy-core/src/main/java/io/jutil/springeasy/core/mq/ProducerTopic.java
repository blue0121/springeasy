package io.jutil.springeasy.core.mq;

import io.jutil.springeasy.core.util.AssertUtil;
import io.jutil.springeasy.core.util.DateUtil;
import lombok.Getter;

import java.time.Duration;
import java.time.LocalDateTime;

/**
 * @author Jin Zheng
 * @since 2026-08-08
 */
@Getter
public class ProducerTopic {
	private final String topic;
	private final LocalDateTime availableTime;

	private ProducerTopic(String topic, LocalDateTime availableTime) {
		AssertUtil.isTrue(topic != null
						&& !topic.isBlank()
						&& topic.length() <= 200,
				"Topic长度1-200");
		AssertUtil.notNull(availableTime, "AvailableTime");
		AssertUtil.isFalse(availableTime.isBefore(DateUtil.now()), "AvailableTime不能早于当前时间");
		this.topic = topic;
		this.availableTime = availableTime;
	}

	public static ProducerTopic create(String topic) {
		return new ProducerTopic(topic, DateUtil.now());
	}

	public static ProducerTopic create(String topic, LocalDateTime delayTime) {
		return new ProducerTopic(topic, delayTime);
	}

	public static ProducerTopic create(String topic, Duration delay) {
		return new ProducerTopic(topic, DateUtil.now().plus(delay));
	}

	@Override
	public String toString() {
		if (availableTime == null) {
			return "ProducerTopic{topic=" + topic + "}";
		}
		return "ProducerTopic{topic=" + topic + ", availableTime=" + availableTime + "}";
	}
}
