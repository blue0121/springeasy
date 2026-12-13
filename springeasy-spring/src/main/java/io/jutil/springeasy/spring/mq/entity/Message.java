package io.jutil.springeasy.spring.mq.entity;

import io.jutil.springeasy.core.mq.ProducerTopic;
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
public class Message {
	private long id;
	private String topic;
	private String content;
	private LocalDateTime createTime;
	private LocalDateTime availableTime;

	public static Message from(ProducerTopic topic, String content) {
		var message = new Message();
		message.setTopic(topic.getTopic());
		message.setContent(content);
		message.setAvailableTime(topic.getAvailableTime());
		return message;
	}

}
