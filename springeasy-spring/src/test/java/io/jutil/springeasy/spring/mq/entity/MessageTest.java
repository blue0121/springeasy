package io.jutil.springeasy.spring.mq.entity;

import io.jutil.springeasy.core.util.DateUtil;
import org.junit.jupiter.api.Assertions;

import java.time.LocalDateTime;

/**
 * @author Jin Zheng
 * @since 2026-08-15
 */
public class MessageTest {

	public static Message create() {
		var now = DateUtil.now();
		return create(now);
	}

	public static Message create(LocalDateTime availableTime) {
		var entity = new Message();
		entity.setId(1L);
		entity.setTopic("topic");
		entity.setContent("content");
		entity.setAvailableTime(availableTime);
		return entity;
	}

	public static void verify(Message entity, long id, String topic, String content,
	                          LocalDateTime createTime, LocalDateTime availableTime) {
		Assertions.assertNotNull(entity);
		if (id > 0) {
			Assertions.assertEquals(id, entity.getId());
		}
		Assertions.assertEquals(topic, entity.getTopic());
		Assertions.assertEquals(content, entity.getContent());
		Assertions.assertTrue(DateUtil.equal(createTime, entity.getCreateTime()));
		Assertions.assertTrue(DateUtil.equal(availableTime, entity.getAvailableTime()));
	}
}
