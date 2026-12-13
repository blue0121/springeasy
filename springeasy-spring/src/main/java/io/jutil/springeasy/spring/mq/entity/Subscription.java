package io.jutil.springeasy.spring.mq.entity;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

/**
 * @author Jin Zheng
 * @since 2026-08-09
 */
@Getter
@Setter
@NoArgsConstructor
public class Subscription {
	private long id;
	private long messageId;
	private String consumerGroup;
	private String consumerId;
	private Status status;
	private int retryCount;
	private LocalDateTime createTime;
	private LocalDateTime expireTime;
	private LocalDateTime nextRetryTime;

	private String topic;
	private String content;
}
