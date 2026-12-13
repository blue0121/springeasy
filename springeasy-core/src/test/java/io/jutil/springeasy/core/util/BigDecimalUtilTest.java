package io.jutil.springeasy.core.util;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

/**
 * @author Jin Zheng
 * @since 2025-07-06
 */
class BigDecimalUtilTest {

	@Test
	void testNullToZero() {
		Assertions.assertEquals(BigDecimal.ZERO, BigDecimalUtil.nullToZero(null));
		Assertions.assertEquals(BigDecimal.ONE, BigDecimalUtil.nullToZero(BigDecimal.ONE));
	}

	@Test
	void testAdd() {
		Assertions.assertEquals(BigDecimal.ZERO, BigDecimalUtil.add(null));
		Assertions.assertEquals(BigDecimal.ZERO, BigDecimalUtil.add(new BigDecimal[]{null}));
		Assertions.assertEquals(BigDecimal.ZERO, BigDecimalUtil.add());
		Assertions.assertEquals(BigDecimal.ZERO, BigDecimalUtil.add(BigDecimal.ZERO));
		Assertions.assertEquals(BigDecimal.ZERO, BigDecimalUtil.add(BigDecimal.ZERO, BigDecimal.ZERO));
		Assertions.assertEquals(BigDecimal.TWO, BigDecimalUtil.add(BigDecimal.ONE, BigDecimal.ONE));
		Assertions.assertEquals(BigDecimal.TEN, BigDecimalUtil.add(BigDecimal.TWO,
				BigDecimal.TWO, BigDecimal.TWO, BigDecimal.TWO, BigDecimal.TWO));
		Assertions.assertEquals(BigDecimal.ONE, BigDecimalUtil.add(BigDecimal.ONE));
	}

	@Test
	void testSubtract() {
		Assertions.assertEquals(BigDecimal.ZERO, BigDecimalUtil.subtract(null));
		Assertions.assertEquals(BigDecimal.ZERO, BigDecimalUtil.subtract(new BigDecimal[]{null}));
		Assertions.assertEquals(BigDecimal.ZERO, BigDecimalUtil.subtract());
		Assertions.assertEquals(BigDecimal.ZERO, BigDecimalUtil.subtract(BigDecimal.ZERO));
		Assertions.assertEquals(BigDecimal.ZERO, BigDecimalUtil.subtract(BigDecimal.ONE, BigDecimal.ONE));
		Assertions.assertEquals(BigDecimal.TWO, BigDecimalUtil.subtract(BigDecimal.TEN,
				BigDecimal.TWO, BigDecimal.TWO, BigDecimal.TWO, BigDecimal.TWO));
		Assertions.assertEquals(BigDecimal.ONE, BigDecimalUtil.subtract(BigDecimal.ONE));
	}

	@Test
	void testIsDifference() {
		Assertions.assertTrue(BigDecimalUtil.isSame(BigDecimal.ZERO, BigDecimal.ZERO));
		Assertions.assertTrue(BigDecimalUtil.isSame(BigDecimal.ONE, BigDecimal.ONE));
		Assertions.assertTrue(BigDecimalUtil.isSame(BigDecimal.TEN, BigDecimal.TEN));
		Assertions.assertTrue(BigDecimalUtil.isSame(new BigDecimal("0"), new BigDecimal("0.00")));
		Assertions.assertTrue(BigDecimalUtil.isSame(new BigDecimal("1"), new BigDecimal("1.00")));
		Assertions.assertTrue(BigDecimalUtil.isSame(new BigDecimal("10"), new BigDecimal("10.00")));
		Assertions.assertFalse(BigDecimalUtil.isSame(new BigDecimal("1"), new BigDecimal("10.00")));
	}
}
