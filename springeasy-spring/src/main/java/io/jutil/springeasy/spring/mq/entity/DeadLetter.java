package io.jutil.springeasy.spring.mq.entity;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.jspecify.annotations.NonNull;

import java.time.LocalDateTime;

/**
 * @author Jin Zheng
 * @since 2026-11-29
 */
@Getter
@Setter
@NoArgsConstructor
public class DeadLetter {
	private long id;
	private long messageId;
	private long subscriptionId;
	private String topic;
	private String consumerGroup;
	private String content;
	private LocalDateTime createTime;

	public static @NonNull DeadLetter from(@NonNull Subscription subscription) {
		var entity = new DeadLetter();
		entity.setMessageId(subscription.getMessageId());
		entity.setSubscriptionId(subscription.getId());
		entity.setTopic(subscription.getTopic());
		entity.setConsumerGroup(subscription.getConsumerGroup());
		entity.setContent(subscription.getContent());
		return entity;
	}
}
