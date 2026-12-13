package io.jutil.springeasy.core.mq;

/**
 * @author Jin Zheng
 * @since 2026-08-08
 */
public interface ConsumerListener {

	void onMessage(ConsumerTopic topic, String message);

}
