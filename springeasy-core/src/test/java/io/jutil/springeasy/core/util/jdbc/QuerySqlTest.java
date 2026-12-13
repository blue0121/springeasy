package io.jutil.springeasy.core.util.jdbc;
import io.jutil.springeasy.core.collection.Sort;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

import java.sql.Date;
import java.sql.Time;
import java.sql.Timestamp;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.Map;

/**
 * @author Jin Zheng
 * @since 2026-04-06
 */
class QuerySqlTest {
	private final Map<String, String> fieldMap = Map.of(
			"id", "e.id", "createTime", "e.create_time");
	private final QuerySql querySql = new QuerySql(fieldMap);
	private final LocalDate date = LocalDate.parse("2026-04-06");
	private final LocalTime time = LocalTime.parse("16:11:30");
	private final LocalDateTime dateTime = LocalDateTime.of(date, time);

	@Test
	void testSql_all() {
		querySql.add("SELECT * FROM auth_user e");
		querySql.where(true,"e.status=?", 0);
		querySql.where("e.code LIKE CONCAT('%',e.code,'%')", "code");
		querySql.where("e.id IN(?)", 1L, 2L, 3L);
		querySql.where("e.create_time>=?", date);
		querySql.where("e.create_time<?", dateTime);
		querySql.where("e.update_time>?", time);
		querySql.setSort(new Sort("id"));
		querySql.setLimit(1, 0);

		Assertions.assertTrue(querySql.isValid());
		Assertions.assertEquals("""
				SELECT * FROM auth_user e \
				WHERE e.status=? AND e.code LIKE CONCAT('%',e.code,'%') AND e.id IN(?,?,?) \
				AND e.create_time>=? AND e.create_time<? AND e.update_time>? \
				ORDER BY e.id DESC LIMIT 1 OFFSET 0""", querySql.toSql());
		Assertions.assertArrayEquals(new Object[]{0, "code", 1L, 2L, 3L,
				Date.valueOf("2026-04-06"), Timestamp.valueOf("2026-04-06 16:11:30"),
				Time.valueOf("16:11:30")}, querySql.toParameters());
	}

	@Test
	void testSql_where() {
		querySql.add("SELECT * FROM auth_user e");
		querySql.where(false,"e.status=?", 0);
		querySql.where("e.code LIKE CONCAT('%',e.code,'%')", "");
		querySql.where("e.id IN(?)", new ArrayList<>());
		querySql.where("e.id IN(?)", new Object[] {});

		Assertions.assertTrue(querySql.isValid());
		Assertions.assertEquals("""
				SELECT * FROM auth_user e""", querySql.toSql());
		Assertions.assertArrayEquals(new Object[]{}, querySql.toParameters());
	}
}
