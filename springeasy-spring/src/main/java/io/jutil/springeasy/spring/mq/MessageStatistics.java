package io.jutil.springeasy.spring.mq;

import io.jutil.springeasy.core.mq.ConsumerTopic;
import lombok.Getter;
import lombok.extern.slf4j.Slf4j;

import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.LongAdder;

/**
 * @author Jin Zheng
 * @since 2026-11-08
 */
@Slf4j
class MessageStatistics {
	@Getter
	private final String topic;
	@Getter
	private final String group;

	private final LongAdder totalCount = new LongAdder();
	private final AtomicInteger remainCount = new AtomicInteger();

	public MessageStatistics(String topic, String group) {
		this.topic = topic;
		this.group = group;
	}

	public static MessageStatistics from(ConsumerTopic topic) {
		return new MessageStatistics(topic.getTopic(), topic.getGroup());
	}

	public int increment() {
		totalCount.increment();
		return remainCount.incrementAndGet();
	}

	public int decrement() {
		return remainCount.decrementAndGet();
	}

	public long getTotalCount() {
		return totalCount.longValue();
	}

	public int getRemainCount() {
		return remainCount.intValue();
	}
}
