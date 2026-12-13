package io.jutil.springeasy.core.mq;

import lombok.Getter;

import java.util.Objects;

/**
 * @author Jin Zheng
 * @since 2026-11-02
 */
@Getter
public class ConsumerTopic {
	private final String topic;
	private final String group;

	private ConsumerTopic(String topic, String group) {
		this.topic = topic;
		this.group = group;
	}

	public static ConsumerTopic create(String topic, String group) {
		return new ConsumerTopic(topic, group);
	}

	public static ConsumerTopic create(String topic) {
		return new ConsumerTopic(topic, null);
	}

	@Override
	public boolean equals(Object o) {
		if (o == null || getClass() != o.getClass()) return false;
		ConsumerTopic that = (ConsumerTopic) o;
		return Objects.equals(topic, that.topic) && Objects.equals(group, that.group);
	}

	@Override
	public int hashCode() {
		return Objects.hash(topic, group);
	}

	@Override
	public String toString() {
		if (group == null || group.isBlank()) {
			return "ConsumerTopic{topic=" + topic + "}";
		}
		return "ConsumerTopic{topic=" + topic + ", group=" + group + "}";
	}
}
