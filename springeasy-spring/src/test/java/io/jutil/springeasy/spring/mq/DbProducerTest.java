package io.jutil.springeasy.spring.mq;

import io.jutil.springeasy.core.mq.ProducerTopic;
import io.jutil.springeasy.core.util.DateUtil;
import io.jutil.springeasy.spring.mq.dao.MessageDao;
import io.jutil.springeasy.spring.mq.entity.Message;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * @author Jin Zheng
 * @since 2026-08-16
 */
@ExtendWith(MockitoExtension.class)
class DbProducerTest {
	@Mock
	MessageDao dao;

	DbProducer producer;

	final String topicName = "topicName";
	final String content = "content";

	@BeforeEach
	public void beforeEach() {
		producer = new DbProducer(dao);
	}

	@Test
	void testSend() {
		var topic = ProducerTopic.create(topicName);
		producer.send(topic, content);

		var captor = ArgumentCaptor.forClass(Message.class);
		Mockito.verify(dao).insertOne(captor.capture());
		var view = captor.getValue();
		this.verify(view, content, DateUtil.now());
	}

	@Test
	void testSendList() {
		var topic = ProducerTopic.create(topicName);
		List<String> contentList = new ArrayList<>();
		for (int i = 0; i < 10; i++) {
			contentList.add(content + i);
		}
		producer.send(topic, contentList);

		var captor = ArgumentCaptor.forClass(List.class);
		Mockito.verify(dao).insertList(captor.capture());
		List<Message> viewList = captor.getValue();
		Assertions.assertEquals(10, viewList.size());
		for (int i = 0; i < 10; i++) {
			var view = viewList.get(i);
			this.verify(view, content + i, DateUtil.now());
		}
	}

	private void verify(Message entity, String content, LocalDateTime availableTime) {
		Assertions.assertNotNull(entity);
		Assertions.assertEquals(topicName, entity.getTopic());
		Assertions.assertEquals(content, entity.getContent());
		Assertions.assertTrue(DateUtil.equal(availableTime, entity.getAvailableTime()));
	}
}
