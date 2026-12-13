package io.jutil.springeasy.core.convert;

import io.jutil.springeasy.core.util.DateUtil;

import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.temporal.TemporalAccessor;
import java.util.Date;

/**
 * @author Jin Zheng
 * @since 2026-12-13
 */
class TemporalAccessorUtil {

	private TemporalAccessorUtil() {}

	public static Date toDate(TemporalAccessor source) {
		if (source instanceof Instant instant) {
			return Date.from(instant);
		}

		if (source instanceof LocalDate date) {
			return Date.from(date.atStartOfDay().atZone(DateUtil.DEFAULT_TIME_ZONE).toInstant());
		}

		if (source instanceof LocalTime time) {
			return Date.from(time.atDate(LocalDate.now(DateUtil.DEFAULT_TIME_ZONE))
					.atZone(DateUtil.DEFAULT_TIME_ZONE).toInstant());
		}

		if (source instanceof LocalDateTime dateTIme) {
			return Date.from(dateTIme.atZone(DateUtil.DEFAULT_TIME_ZONE).toInstant());
		}
		return null;
	}
}
