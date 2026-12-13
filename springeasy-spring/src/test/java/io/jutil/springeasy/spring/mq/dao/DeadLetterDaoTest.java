package io.jutil.springeasy.spring.mq.dao;

import io.jutil.springeasy.core.util.DateUtil;
import io.jutil.springeasy.spring.mq.entity.DeadLetter;
import io.jutil.springeasy.spring.mq.entity.DeadLetterTest;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;

/**
 * @author Jin Zheng
 * @since 2026-11-29
 */
public abstract class DeadLetterDaoTest {
	@Autowired
	DeadLetterDao dao;

	@Autowired
	JdbcTemplate jdbcTemplate;

	@BeforeEach
	public void beforeEach() {
		jdbcTemplate.update("TRUNCATE TABLE mq_dead_letter");
	}

	@Test
	public void testInsertOne() {
		var entity = DeadLetterTest.create();
		Assertions.assertEquals(1, dao.insertOne(entity));

		var view = dao.selectOne(entity.getId());
		this.verify(view, entity.getId());
	}

	private void verify(DeadLetter view, long id) {
		var now = DateUtil.now();
		DeadLetterTest.verify(view, id, 1L, 2L, "topic",
				"consumerGroup", "content", now);
	}
}
