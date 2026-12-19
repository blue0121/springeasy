package io.jutil.springeasy.test.util;

import lombok.extern.slf4j.Slf4j;

import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.time.temporal.TemporalUnit;

/**
 * @author Jin Zheng
 * @since 2022-12-20
 */
@Slf4j
public class DateUtil {
	public static ZoneId DEFAULT_TIME_ZONE = ZoneId.of("Asia/Shanghai");

	public static final DateTimeFormatter DATE_TIME_FORMATTER =
			DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

	private DateUtil() {
	}

	/**
	 * 当前时间，精确到秒
	 *
	 * @return
	 */
	public static LocalDateTime now() {
		return now(ChronoUnit.SECONDS);
	}

	public static LocalDateTime now(TemporalUnit unit) {
		var now = LocalDateTime.now(DEFAULT_TIME_ZONE);
		return now.truncatedTo(unit);
	}

	@SuppressWarnings("java:S1221")
	public static boolean equal(LocalDateTime time1, LocalDateTime time2) {
		return equal(time1, time2, 10, ChronoUnit.SECONDS);
	}


	@SuppressWarnings("java:S1221")
	public static boolean equal(LocalDateTime time1, LocalDateTime time2, int value, TemporalUnit unit) {
		var ts1 = time1.toInstant(ZoneOffset.UTC).toEpochMilli();
		var ts2 = time2.toInstant(ZoneOffset.UTC).toEpochMilli();
		return equal(ts1, ts2, value, unit);
	}

	@SuppressWarnings("java:S1221")
	public static boolean equal(long time1, long time2) {
		return equal(time1, time2, 10, ChronoUnit.SECONDS);
	}

	@SuppressWarnings("java:S1221")
	public static boolean equal(long time1, long time2, int value, TemporalUnit unit) {
		var in = unit.getDuration().toMillis() * value;
		return Math.abs(time1 - time2) <= in;
	}

	public static String format(LocalDateTime dateTime) {
		return dateTime.format(DATE_TIME_FORMATTER);
	}

}
