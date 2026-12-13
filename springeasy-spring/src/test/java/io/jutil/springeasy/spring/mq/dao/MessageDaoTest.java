package io.jutil.springeasy.spring.mq.dao;

import io.jutil.springeasy.core.mq.ConsumerTopic;
import io.jutil.springeasy.core.util.DateUtil;
import io.jutil.springeasy.spring.mq.entity.Message;
import io.jutil.springeasy.spring.mq.entity.MessageTest;
import io.jutil.springeasy.spring.mq.entity.SubscriptionTest;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;

import java.util.ArrayList;
import java.util.List;

/**
 * @author Jin Zheng
 * @since 2026-08-15
 */
public abstract class MessageDaoTest {
	@Autowired
	MessageDao dao;

	@Autowired
	SubscriptionDao subscriptionDao;

	@Autowired
	JdbcTemplate jdbcTemplate;

	@BeforeEach
	public void beforeEach() {
		jdbcTemplate.update("DELETE FROM mq_message");
	}

	@Test
	public void testInsertOne() {
		var now = DateUtil.now();
		var entity = MessageTest.create(now);
		Assertions.assertEquals(1, dao.insertOne(entity));

		var view = dao.selectOne(entity.getId());
		this.verify(view, entity.getId());
	}

	@Test
	public void testInsertList() {
		int count = 200;
		List<Message> list = new ArrayList<>();
		for (int i = 0; i < count; i++) {
			list.add(MessageTest.create());
		}
		Assertions.assertEquals(count, dao.insertList(list));

		var sql = "SELECT * FROM mq_message ORDER BY id ASC";
		var viewList = jdbcTemplate.query(sql, new MessageDao.MessageRowMapper());
		Assertions.assertEquals(count, viewList.size());
		for (int i = 0; i < count; i++) {
			var id = list.get(i).getId();
			var view = viewList.get(i);
			this.verify(view, id);
		}
	}

	@Test
	public void testListReady() {
		var now = DateUtil.now();
		var entity = MessageTest.create(now);
		Assertions.assertEquals(1, dao.insertOne(entity));

		var topic = ConsumerTopic.create(entity.getTopic(), "group");
		var startTime = now.minusSeconds(10);
		var endTime = now.plusSeconds(10);
		var list = dao.listReady(topic, 10, startTime, endTime);
		Assertions.assertEquals(1, list.size());
		this.verify(list.getFirst(), entity.getId());
	}

	@Test
	public void testListReady_whenExist() {
		var now = DateUtil.now();
		var entity = MessageTest.create(now);
		Assertions.assertEquals(1, dao.insertOne(entity));

		var subscription = SubscriptionTest.create(entity.getId());
		Assertions.assertEquals(1, subscriptionDao.insertOne(subscription));

		var topic = ConsumerTopic.create(entity.getTopic(), subscription.getConsumerGroup());
		var startTime = now.minusSeconds(10);
		var endTime = now.plusSeconds(10);
		Assertions.assertTrue(dao.listReady(topic, 10, startTime, endTime).isEmpty());
	}

	@Test
	public void testPurge() {
		var now = DateUtil.now();
		var entity = MessageTest.create(now.minusMinutes(1));
		Assertions.assertEquals(1, dao.insertOne(entity));
		Assertions.assertEquals(1, dao.purge(now));

		var topic = ConsumerTopic.create(entity.getTopic(), "group");
		var startTime = now.minusSeconds(10);
		var endTime = now.plusSeconds(10);
		var list = dao.listReady(topic, 10, startTime, endTime);
		Assertions.assertTrue(list.isEmpty());
	}

	private void verify(Message view, long id) {
		var now = DateUtil.now();
		MessageTest.verify(view, id, "topic", "content", now, now);
	}
}
