package io.jutil.springeasy.core.mq;

import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;

import java.util.List;

/**
 * @author Jin Zheng
 * @since 2026-08-08
 */
public interface Producer {

	void send(@NonNull ProducerTopic topic, @NonNull String content);

	void send(@NonNull ProducerTopic topic, @Nullable List<String> contentList);

}
