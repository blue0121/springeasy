package io.jutil.springeasy.spring.mq.dao;

import io.jutil.springeasy.core.mq.ConsumerTopic;
import io.jutil.springeasy.core.util.DateUtil;
import io.jutil.springeasy.spring.mq.entity.Message;
import io.jutil.springeasy.spring.mq.entity.MessageTest;
import io.jutil.springeasy.spring.mq.entity.Status;
import io.jutil.springeasy.spring.mq.entity.Subscription;
import io.jutil.springeasy.spring.mq.entity.SubscriptionTest;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;

import java.time.LocalDateTime;
import java.util.List;

/**
 * @author Jin Zheng
 * @since 2026-08-16
 */
public abstract class SubscriptionDaoTest {
	@Autowired
	SubscriptionDao dao;

	@Autowired
	MessageDao messageDao;

	@Autowired
	JdbcTemplate jdbcTemplate;

	@BeforeEach
	public void beforeEach() {
		jdbcTemplate.update("DELETE FROM mq_message");
	}

	@Test
	public void testInsertOne() {
		var message = this.create();

		var entity = SubscriptionTest.create(message.getId());
		Assertions.assertEquals(1, dao.insertOne(entity));

		var view = dao.selectOne(entity.getId());
		this.verify(view, entity.getId(), message.getId());
	}

	private Message create() {
		var now = DateUtil.now();
		var message = MessageTest.create(now);
		Assertions.assertEquals(1, messageDao.insertOne(message));
		return message;
	}

	@Test
	public void testListInFlight() {
		var now = DateUtil.now();
		var expireTime = now.minusMinutes(1);
		var message = this.create();
		var entity = SubscriptionTest.create(message.getId(), expireTime, expireTime);
		entity.setStatus(Status.INFLIGHT);
		Assertions.assertEquals(1, dao.insertOne(entity));

		var topic = ConsumerTopic.create(message.getTopic(), entity.getConsumerGroup());
		var list = dao.listInFlight(topic, 10, now);
		Assertions.assertEquals(1, list.size());
		this.verify(list.getFirst(), entity.getId(), message.getId(), 1, 0,
				expireTime, expireTime, message.getTopic(), message.getContent());
	}

	@Test
	public void testListFailed() {
		var now = DateUtil.now();
		var expireTime = now.minusMinutes(1);
		var message = this.create();
		var entity = SubscriptionTest.create(message.getId(), expireTime, expireTime);
		entity.setStatus(Status.FAILED);
		Assertions.assertEquals(1, dao.insertOne(entity));

		var topic = ConsumerTopic.create(message.getTopic(), entity.getConsumerGroup());
		var list = dao.listFailed(topic, 10, now);
		Assertions.assertEquals(1, list.size());
		this.verify(list.getFirst(), entity.getId(), message.getId(), 3, 0,
				expireTime, expireTime, message.getTopic(), message.getContent());
	}

	@Test
	void testCanDeliver() {
		var message = this.create();
		var entity = SubscriptionTest.create(message.getId());
		entity.setStatus(Status.FAILED);
		Assertions.assertEquals(1, dao.insertOne(entity));

		var now = DateUtil.now();
		var expireTime = now.plusMinutes(1);
		Assertions.assertTrue(dao.canDeliver(entity.getId(), "consumerId2",
				entity.getConsumerId(), expireTime));
		var view = dao.selectOne(entity.getId());
		SubscriptionTest.verify(view, entity.getId(), message.getId(), "consumerGroup",
				"consumerId2", 1, 0, now, expireTime, now);
	}

	@Test
	public void testUpdateExpireTime() {
		var message = this.create();

		var entity = SubscriptionTest.create(message.getId());
		entity.setStatus(Status.INFLIGHT);
		Assertions.assertEquals(1, dao.insertOne(entity));

		var expireTime = message.getAvailableTime().plusMinutes(1);
		Assertions.assertEquals(1,
				dao.updateExpireTime(List.of(entity.getId()), entity.getConsumerId(), expireTime));
		var view = dao.selectOne(entity.getId());
		this.verify(view, entity.getId(), message.getId(), 1, 0,
				expireTime, message.getAvailableTime());
	}

	@Test
	public void testUpdateExpireTime_whenNotInFlight() {
		var message = this.create();

		var entity = SubscriptionTest.create(message.getId());
		entity.setStatus(Status.INFLIGHT);
		Assertions.assertEquals(1, dao.insertOne(entity));

		var expireTime = message.getAvailableTime().plusMinutes(1);
		Assertions.assertEquals(0,
				dao.updateExpireTime(List.of(entity.getId()), "uuid", expireTime));
		var view = dao.selectOne(entity.getId());
		this.verify(view, entity.getId(), message.getId(), 1, 0,
				message.getAvailableTime(), message.getAvailableTime());
	}

	@Test
	public void testUpdateExpireTime_whenNotSameConsumerId() {
		var message = this.create();

		var entity = SubscriptionTest.create(message.getId());
		Assertions.assertEquals(1, dao.insertOne(entity));

		var expireTime = message.getAvailableTime().plusMinutes(1);
		Assertions.assertEquals(0,
				dao.updateExpireTime(List.of(entity.getId()), entity.getConsumerId(), expireTime));
		var view = dao.selectOne(entity.getId());
		this.verify(view, entity.getId(), message.getId(), 0, 0,
				message.getAvailableTime(), message.getAvailableTime());
	}

	@Test
	public void testFinish_whenSucceed() {
		var message = this.create();

		var entity = SubscriptionTest.create(message.getId());
		entity.setStatus(Status.INFLIGHT);
		Assertions.assertEquals(1, dao.insertOne(entity));

		var expireTime = message.getAvailableTime().plusMinutes(1);
		Assertions.assertEquals(1, dao.finish(entity.getId(), entity.getConsumerId(),
				Status.SUCCEED, null));
		var view = dao.selectOne(entity.getId());
		this.verify(view, entity.getId(), message.getId(), 2, 0,
				message.getAvailableTime(), message.getAvailableTime());
	}

	@Test
	public void testFinish_whenFailed() {
		var message = this.create();

		var entity = SubscriptionTest.create(message.getId());
		entity.setStatus(Status.INFLIGHT);
		Assertions.assertEquals(1, dao.insertOne(entity));

		var expireTime = message.getAvailableTime().plusMinutes(1);
		Assertions.assertEquals(1, dao.finish(entity.getId(), entity.getConsumerId(),
				Status.FAILED, expireTime));
		var view = dao.selectOne(entity.getId());
		this.verify(view, entity.getId(), message.getId(), 3, 1,
				message.getAvailableTime(), expireTime);
	}

	private void verify(Subscription view, long id, long messageId) {
		var now = DateUtil.now();
		SubscriptionTest.verify(view, id, messageId, "consumerGroup",
				"consumerId", 0, 0, now, now, now);
	}

	private void verify(Subscription view, long id, long messageId, int status, int retryCount,
	                    LocalDateTime expireTime, LocalDateTime nextRetryTime) {
		var now = DateUtil.now();
		SubscriptionTest.verify(view, id, messageId, "consumerGroup",
				"consumerId", status, retryCount, now, expireTime, nextRetryTime);
	}

	private void verify(Subscription view, long id, long messageId, int status, int retryCount,
	                    LocalDateTime expireTime, LocalDateTime nextRetryTime,
	                    String topic, String content) {
		var now = DateUtil.now();
		SubscriptionTest.verify(view, id, messageId, "consumerGroup",
				"consumerId", status, retryCount, now, expireTime, nextRetryTime);
		Assertions.assertEquals(topic, view.getTopic());
		Assertions.assertEquals(content, view.getContent());
	}
}
