package io.jutil.springeasy.redis.id;

import io.jutil.springeasy.core.id.CyclicCounter;
import io.jutil.springeasy.redis.RedisTest;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.test.context.ActiveProfiles;

/**
 * @author Jin Zheng
 * @since 2025-07-16
 */
@ActiveProfiles("counter")
class RedisCyclicCounterIT extends RedisTest {
	@Autowired
	@Qualifier("test1")
	CyclicCounter test1Counter;

	@Autowired
	@Qualifier("test2")
	CyclicCounter test2Counter;

	final String key = "key";

	@Test
	void testCounter1() {
		var option = test1Counter.getOption(key);
		Assertions.assertEquals("test1", test1Counter.getId());
		Assertions.assertEquals(CyclicCounter.Type.REDIS, test1Counter.getType());
		Assertions.assertEquals(1, option.min());
		Assertions.assertEquals(999, option.max());
		Assertions.assertEquals(3, option.length());
	}

	@Test
	void testCounter2() {
		var option = test2Counter.getOption(key);
		Assertions.assertEquals("test2", test2Counter.getId());
		Assertions.assertEquals(CyclicCounter.Type.REDIS, test2Counter.getType());
		Assertions.assertEquals(1, option.min());
		Assertions.assertEquals(3, option.max());
		Assertions.assertEquals(3, option.length());
	}

	@Test
	void testCyclicNext() {
		Assertions.assertEquals("001", test2Counter.next(key));
		Assertions.assertEquals("002", test2Counter.next(key));
		Assertions.assertEquals("003", test2Counter.next(key));
		Assertions.assertEquals("001", test2Counter.next(key));
	}
}
