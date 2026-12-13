package io.jutil.springeasy.spring.mq;

import io.jutil.springeasy.core.mq.ProducerTopic;
import io.jutil.springeasy.core.util.DateUtil;
import io.jutil.springeasy.core.util.WaitUtil;
import io.jutil.springeasy.spring.mq.dao.DeadLetterDao;
import io.jutil.springeasy.spring.mq.dao.MessageDao;
import io.jutil.springeasy.spring.mq.dao.SubscriptionDao;
import io.jutil.springeasy.spring.mq.entity.DeadLetterTest;
import io.jutil.springeasy.spring.mq.entity.Message;
import io.jutil.springeasy.spring.mq.entity.MessageTest;
import io.jutil.springeasy.spring.mq.entity.Status;
import io.jutil.springeasy.spring.mq.entity.SubscriptionTest;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;

import java.util.List;

/**
 * @author Jin Zheng
 * @since 2026-11-17
 */
public abstract class DbProducerConsumerTest {
	@Autowired
	DbProducer producer;

	@Autowired
	TestConsumer1 consumer1;

	@Autowired
	TestConsumer2 consumer2;

	@Autowired
	SubscriptionDao subscriptionDao;

	@Autowired
	MessageDao messageDao;

	@Autowired
	JdbcTemplate jdbcTemplate;

	final String failedTopic = "failed_topic";
	final String topic = "test_topic";
	final String content1 = "test_content1";
	final String content2 = "test_content2";

	@BeforeEach
	public void beforeEach() {
		jdbcTemplate.update("DELETE FROM mq_message");
		jdbcTemplate.update("DELETE FROM mq_dead_letter");
		consumer1.getMessageList().clear();
		consumer2.getMessageList().clear();
	}

	@Test
	public void testProduceAndConsume() {
		var contentList = List.of(content1,  content2);
		producer.send(ProducerTopic.create(topic), contentList);
		this.verify();
		WaitUtil.sleep(2000);

		var topic1 = consumer1.getTopic();
		Assertions.assertEquals(contentList, consumer1.getMessageList());
		Assertions.assertEquals(topic, topic1.getTopic());
		Assertions.assertEquals("group1", topic1.getGroup());

		var topic2 = consumer2.getTopic();
		Assertions.assertEquals(contentList, consumer2.getMessageList());
		Assertions.assertEquals(topic, topic2.getTopic());
		Assertions.assertEquals("group2", topic2.getGroup());
	}

	private Message create() {
		var now = DateUtil.now();
		var message = MessageTest.create(now);
		message.setTopic(topic);
		message.setContent(content1);
		Assertions.assertEquals(1, messageDao.insertOne(message));
		return message;
	}

	@Test
	public void testInflight() {
		var now = DateUtil.now();
		var expireTime = now.minusMinutes(1);
		var message = this.create();
		var entity = SubscriptionTest.create(message.getId(), expireTime, expireTime);
		entity.setConsumerGroup("group1");
		entity.setStatus(Status.INFLIGHT);
		Assertions.assertEquals(1, subscriptionDao.insertOne(entity));
		WaitUtil.sleep(2000);

		var topic1 = consumer1.getTopic();
		Assertions.assertEquals(List.of(content1), consumer1.getMessageList());
		Assertions.assertEquals(topic, topic1.getTopic());
		Assertions.assertEquals("group1", topic1.getGroup());

		var topic2 = consumer2.getTopic();
		Assertions.assertEquals(List.of(content1), consumer2.getMessageList());
		Assertions.assertEquals(topic, topic2.getTopic());
		Assertions.assertEquals("group2", topic2.getGroup());
	}

	@Test
	public void testFailed() {
		var now = DateUtil.now();
		var expireTime = now.minusMinutes(1);
		var message = this.create();
		var entity = SubscriptionTest.create(message.getId(), expireTime, expireTime);
		entity.setConsumerGroup("group1");
		entity.setStatus(Status.FAILED);
		Assertions.assertEquals(1, subscriptionDao.insertOne(entity));
		WaitUtil.sleep(2000);

		var topic1 = consumer1.getTopic();
		Assertions.assertEquals(List.of(content1), consumer1.getMessageList());
		Assertions.assertEquals(topic, topic1.getTopic());
		Assertions.assertEquals("group1", topic1.getGroup());

		var topic2 = consumer2.getTopic();
		Assertions.assertEquals(List.of(content1), consumer2.getMessageList());
		Assertions.assertEquals(topic, topic2.getTopic());
		Assertions.assertEquals("group2", topic2.getGroup());
	}

	@Test
	public void testFailed2() {
		producer.send(ProducerTopic.create(failedTopic), content1);
		WaitUtil.sleep(4000);

		var now = DateUtil.now();
		var sql = "SELECT * FROM mq_dead_letter ORDER BY id ASC";
		var list = jdbcTemplate.query(sql, new DeadLetterDao.DeadLetterRowMapper());
		Assertions.assertEquals(1, list.size());
		DeadLetterTest.verify(list.getFirst(), 0L, 0L, 0L, failedTopic,
				"failed_group", content1, now);
	}

	private void verify() {
		var now = DateUtil.now();
		var sql = "SELECT * FROM mq_message ORDER BY id ASC";
		var list = jdbcTemplate.query(sql, new MessageDao.MessageRowMapper());
		Assertions.assertEquals(2, list.size());
		MessageTest.verify(list.getFirst(), 0, topic, content1, now, now);
		MessageTest.verify(list.getLast(), 0, topic, content2, now, now);
	}
}
