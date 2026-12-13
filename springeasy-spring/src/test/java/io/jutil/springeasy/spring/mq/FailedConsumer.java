package io.jutil.springeasy.spring.mq;

import io.jutil.springeasy.core.mq.ConsumerTopic;
import org.springframework.stereotype.Component;

/**
 * @author Jin Zheng
 * @since 2026-11-17
 */
@Component
public class FailedConsumer implements SpringConsumerListener {

	@Override
	public void onMessage(ConsumerTopic topic, String message) {
		throw new IllegalArgumentException(message);
	}

	@Override
	public String getId() {
		return "failedConsumer";
	}
}
