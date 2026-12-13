package io.jutil.springeasy.core.mq;

import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;

import java.util.concurrent.ExecutorService;

/**
 * @author Jin Zheng
 * @since 2026-08-08
 */
public interface Consumer {

	void subscribe(@NonNull ConsumerTopic topic, @NonNull ConsumerListener listener,
	               @Nullable ExecutorService executor);

	void unsubscribe(@NonNull ConsumerTopic topic);

}
