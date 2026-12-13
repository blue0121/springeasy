package io.jutil.springeasy.spring.mq;

import io.jutil.springeasy.core.mq.ConsumerTopic;
import lombok.Getter;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

/**
 * @author Jin Zheng
 * @since 2026-11-17
 */
@Getter
@Component
public class TestConsumer2 implements SpringConsumerListener {
	private ConsumerTopic topic;
	private final List<String> messageList = new ArrayList<>();

	@Override
	public void onMessage(ConsumerTopic topic, String message) {
		this.topic = topic;
		messageList.add(message);
	}

	@Override
	public String getId() {
		return "testConsumer2";
	}
}
