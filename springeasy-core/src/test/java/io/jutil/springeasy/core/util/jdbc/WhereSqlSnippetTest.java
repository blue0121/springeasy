package io.jutil.springeasy.core.util.jdbc;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

import java.sql.Date;
import java.sql.Time;
import java.sql.Timestamp;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;

/**
 * @author Jin Zheng
 * @since 2026-04-07
 */
class WhereSqlSnippetTest {
	private final WhereSqlSnippet sqlSnippet = new WhereSqlSnippet();
	private final LocalDate date = LocalDate.parse("2026-04-06");
	private final LocalTime time = LocalTime.parse("16:11:30");
	private final LocalDateTime dateTime = LocalDateTime.of(date, time);

	@Test
	void testSql_all() {
		sqlSnippet.where(true,"e.status=?", 0);
		sqlSnippet.where("e.code LIKE CONCAT('%',e.code,'%')", "code");
		sqlSnippet.where("e.id IN(?)", 1L, 2L, 3L);
		sqlSnippet.where("e.create_time>=?", date);
		sqlSnippet.where("e.create_time<?", dateTime);
		sqlSnippet.where("e.update_time>?", time);

		Assertions.assertTrue(sqlSnippet.isValid());
		Assertions.assertEquals("""
				 WHERE e.status=? AND e.code LIKE CONCAT('%',e.code,'%') AND e.id IN(?,?,?) \
				AND e.create_time>=? AND e.create_time<? AND e.update_time>?""", sqlSnippet.toSql());
		Assertions.assertArrayEquals(new Object[]{0, "code", 1L, 2L, 3L,
				Date.valueOf("2026-04-06"), Timestamp.valueOf("2026-04-06 16:11:30"),
				Time.valueOf("16:11:30")}, sqlSnippet.toParameters());
	}

	@Test
	void testSql_where() {
		sqlSnippet.where(false,"e.status=?", 0);
		sqlSnippet.where("e.code LIKE CONCAT('%',e.code,'%')", "");
		sqlSnippet.where("e.id IN(?)", new ArrayList<>());
		sqlSnippet.where("e.id IN(?)", new Object[] {});

		Assertions.assertFalse(sqlSnippet.isValid());
		Assertions.assertEquals("", sqlSnippet.toSql());
		Assertions.assertArrayEquals(new Object[]{}, sqlSnippet.toParameters());
	}
}
