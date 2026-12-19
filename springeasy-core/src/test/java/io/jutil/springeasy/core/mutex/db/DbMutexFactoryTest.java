package io.jutil.springeasy.core.mutex.db;

import io.jutil.springeasy.core.DataBaseTest;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;

import javax.sql.DataSource;

/**
 * @author Jin Zheng
 * @since 2026-12-19
 */
class DbMutexFactoryTest implements DataBaseTest {
	@Autowired
	DataSource dataSource;

	@Autowired
	JdbcTemplate jdbcTemplate;

	DbMutexFactory factory;

	final String table = "schedule_lock";
	final int second = 10;
	final String key = "key123";
	String instanceId;

	@BeforeEach
	void beforeEach() {
		this.factory = new DbMutexFactory(dataSource, table);
		factory.setKeepAliveSec(second / 5);
		factory.setExpireSec(second);
		this.instanceId = factory.getInstanceId();
		jdbcTemplate.update("TRUNCATE TABLE " + table);
	}

	@Test
	void testGetter() {
		Assertions.assertTrue(factory.getKeepAliveSec() > 0);
		Assertions.assertTrue(factory.getExpireSec() > 0);
		Assertions.assertNotNull(factory.getSqlExecutor());
		Assertions.assertNotNull(factory.getScheduler());
	}

	@Test
	void testCreate1() {
		var m1 = factory.create(key);
		var m2 = factory.create(key);
		Assertions.assertNotSame(m1, m2);
	}

	@Test
	void testCreate2() {
		var m1 = factory.create("job123");
		var m2 = factory.create("job123");
		Assertions.assertNotSame(m1, m2);
	}
}
