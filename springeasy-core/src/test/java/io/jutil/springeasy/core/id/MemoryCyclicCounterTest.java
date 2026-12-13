package io.jutil.springeasy.core.id;

import jakarta.validation.ValidationException;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/**
 * @author Jin Zheng
 * @since 2025-07-16
 */
class MemoryCyclicCounterTest {
	CyclicCounter cyclicCounter;

	CyclicCounter.Option defaultOption;
	CyclicCounter.Option option1;

	final String id = "id123";

	@BeforeEach
	void beforeEach() {
		this.defaultOption = new CyclicCounter.Option(1, 999, 3);
		this.option1 = new CyclicCounter.Option(1, 3, 3);
		this.cyclicCounter = new MemoryCyclicCounter(id, defaultOption);
	}

	@Test
	void testValidate() {
		Assertions.assertThrows(ValidationException.class,
				() -> cyclicCounter.putOption("key", new CyclicCounter.Option(0, 0, 0)));
	}

	@Test
	void testPutGetOption() {
		var key = "option1";
		var view = cyclicCounter.getOption(key);
		Assertions.assertEquals(defaultOption, view);

		cyclicCounter.putOption(key, option1);
		view = cyclicCounter.getOption(key);
		Assertions.assertEquals(option1, view);
	}

	@Test
	void testNext() {
		var key = "option1";
		Assertions.assertEquals("001", cyclicCounter.next(key));
		Assertions.assertEquals("002", cyclicCounter.next(key));
	}

	@Test
	void testCyclicNext() {
		var key = "option1";
		cyclicCounter.putOption(key, option1);
		Assertions.assertEquals("001", cyclicCounter.next(key));
		Assertions.assertEquals("002", cyclicCounter.next(key));
		Assertions.assertEquals("003", cyclicCounter.next(key));
		Assertions.assertEquals("001", cyclicCounter.next(key));
	}

	@Test
	void testGetType() {
		Assertions.assertEquals(CyclicCounter.Type.MEMORY, cyclicCounter.getType());
	}

	@Test
	void testGetId() {
		Assertions.assertEquals(id, cyclicCounter.getId());
	}
}
