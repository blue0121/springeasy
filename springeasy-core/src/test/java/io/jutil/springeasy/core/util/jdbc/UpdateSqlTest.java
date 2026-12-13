package io.jutil.springeasy.core.util.jdbc;

import com.alibaba.fastjson2.JSON;
import com.alibaba.fastjson2.JSONArray;
import com.alibaba.fastjson2.JSONObject;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

import java.sql.Timestamp;
import java.time.LocalDateTime;

/**
 * @author Jin Zheng
 * @since 2026-04-08
 */
class UpdateSqlTest {
	private final LocalDateTime now = LocalDateTime.parse("2026-04-06T16:11:30");
	private final JSONObject jsonObject = JSON.parseObject("""
			{"key1":"value1","key2":"value2"}""");
	private final JSONArray jsonArray = JSON.parseArray("""
			[{"key":"value1"},{"key":"value2"}]""");

	@Test
	void testToSql_mysql() {
		var updateSql = new UpdateSql("auth_user", DatabaseProduct.MYSQL);
		updateSql.where(true,"id=?", 1L);
		this.addSet(updateSql);
		Assertions.assertTrue(updateSql.isValid());
		Assertions.assertEquals("""
				UPDATE auth_user SET name=?,login_time=?,status=?,type_id=?,jsonObject=?,jsonArray=?,\
				operation=?,update_time=NOW() WHERE id=?""",
				updateSql.toSql());
		Assertions.assertArrayEquals(new Object[]{"blue", Timestamp.valueOf("2026-04-06 16:11:30"),
						1, 2L, jsonObject.toString(), jsonArray.toString(), 1, 1L},
				updateSql.toParameters());
	}

	@Test
	void testToSql_postgresql() {
		var updateSql = new UpdateSql("auth_user", DatabaseProduct.POSTGRESQL);
		updateSql.where(true,"id=?", 1L);
		this.addSet(updateSql);
		Assertions.assertTrue(updateSql.isValid());
		Assertions.assertEquals("""
				UPDATE auth_user SET name=?,login_time=?,status=?,type_id=?,jsonObject=?::jsonb,\
				jsonArray=?::jsonb,operation=?,update_time=NOW() WHERE id=?""",
				updateSql.toSql());
		Assertions.assertArrayEquals(new Object[]{"blue", Timestamp.valueOf("2026-04-06 16:11:30"),
						1, 2L, jsonObject.toString(), jsonArray.toString(), 1, 1L},
				updateSql.toParameters());
	}

	private void addSet(UpdateSql updateSql) {
		updateSql.addSet("name", "blue");
		updateSql.addSet("login_time", now);
		updateSql.addSet(true, "status", 1);
		updateSql.addSet(true, "type_id", 2L);
		updateSql.addSet("jsonObject", jsonObject);
		updateSql.addSet("jsonArray", jsonArray);
		updateSql.addSet("operation", Operation.ADD);
		updateSql.addExpressionSet(true, "update_time=NOW()");
	}

	@Test
	void testToSql_invalid1() {
		var updateSql = new UpdateSql("auth_user", DatabaseProduct.MYSQL);
		updateSql.where(true,"id=?", 1L);
		Assertions.assertFalse(updateSql.isValid());
		Assertions.assertEquals("UPDATE auth_user SET  WHERE id=?", updateSql.toSql());
		Assertions.assertArrayEquals(new Object[]{1L}, updateSql.toParameters());
	}

	@Test
	void testToSql_invalid2() {
		var updateSql = new UpdateSql("auth_user", DatabaseProduct.MYSQL);
		updateSql.where(false,"id=?", 1L);
		updateSql.addSet("name", "blue");
		Assertions.assertFalse(updateSql.isValid());
		Assertions.assertEquals("UPDATE auth_user SET name=?", updateSql.toSql());
		Assertions.assertArrayEquals(new Object[]{"blue"}, updateSql.toParameters());
	}
}
