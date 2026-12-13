package io.jutil.springeasy.core.util;

import java.math.BigDecimal;

/**
 * @author Jin Zheng
 * @since 2025-07-06
 */
public class BigDecimalUtil {

	private BigDecimalUtil() {}

	public static BigDecimal add(BigDecimal...values) {
		if (values == null || values.length == 0) {
			return BigDecimal.ZERO;
		}
		if (values.length == 1) {
			return nullToZero(values[0]);
		}

		var result = BigDecimal.ZERO;
		for (var value : values) {
			result = result.add(nullToZero(value));
		}
		return result;
	}

	public static BigDecimal subtract(BigDecimal...values) {
		if (values == null || values.length == 0) {
			return BigDecimal.ZERO;
		}
		if (values.length == 1) {
			return nullToZero(values[0]);
		}
		var result = nullToZero(values[0]);
		for (int i = 1; i < values.length; i++) {
			result = result.subtract(nullToZero(values[i]));
		}
		return result;
	}

	public static BigDecimal nullToZero(BigDecimal value) {
		return value == null ? BigDecimal.ZERO : value;
	}

	public static boolean isSame(BigDecimal...values) {
		if (values == null || values.length <= 1) {
			return true;
		}
		var first = nullToZero(values[0]);
		for (int i = 1; i < values.length; i++) {
			var second = nullToZero(values[i]);
			if (first.compareTo(second) != 0) {
				return false;
			}
			first = second;
		}
		return true;
	}
}
