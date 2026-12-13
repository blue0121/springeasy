package io.jutil.springeasy.core.util.jdbc;

import com.alibaba.fastjson2.JSON;
import com.alibaba.fastjson2.JSONArray;
import com.alibaba.fastjson2.JSONObject;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.sql.Date;
import java.time.LocalDate;

/**
 * @author Jin Zheng
 * @since 2026-04-18
 */
class InsertOrUpdateSqlTest {
	private final LocalDate date = LocalDate.parse("2026-04-06");
	private final JSONObject jsonObject = JSON.parseObject("""
			{"key1":"value1","key2":"value2"}""");
	private final JSONArray jsonArray = JSON.parseArray("""
			[{"key":"value1"},{"key":"value2"}]""");

	@Test
	void testToSql_mysql() {
		var insertSql = new InsertOrUpdateSql("auth_user", DatabaseProduct.MYSQL);
		this.addValue(insertSql);
		this.addSet(insertSql);
		Assertions.assertTrue(insertSql.isValid());
		Assertions.assertEquals("""
				INSERT INTO auth_user (id,name,status,birthday,jsonObject,jsonArray,operation,\
				update_time) VALUES (?,?,?,?,?,?,?,NOW()) ON DUPLICATE KEY UPDATE name=VALUES(name),\
				status=VALUES(status),birthday=VALUES(birthday),jsonObject=VALUES(jsonObject),\
				jsonArray=VALUES(jsonArray),operation=VALUES(operation),update_time=NOW()""",
				insertSql.toSql());
		Assertions.assertArrayEquals(new Object[]{1L, "blue", 0, Date.valueOf("2026-04-06"),
						jsonObject.toString(), jsonArray.toString(), 1},
				insertSql.toParameters());
	}

	@Test
	void testToSql_postgresql() {
		var insertSql = new InsertOrUpdateSql("auth_user", DatabaseProduct.POSTGRESQL);
		insertSql.addConflict("id");
		this.addValue(insertSql);
		this.addSet(insertSql);
		Assertions.assertTrue(insertSql.isValid());
		Assertions.assertEquals("""
				INSERT INTO auth_user (id,name,status,birthday,jsonObject,jsonArray,operation,\
				update_time) VALUES (?,?,?,?,?::jsonb,?::jsonb,?,NOW()) ON CONFLICT (id) DO UPDATE SET \
				name=EXCLUDED.name,status=EXCLUDED.status,birthday=EXCLUDED.birthday,jsonObject=EXCLUDED.jsonObject,\
				jsonArray=EXCLUDED.jsonArray,operation=EXCLUDED.operation,update_time=NOW()""",
				insertSql.toSql());
		Assertions.assertArrayEquals(new Object[]{1L, "blue", 0, Date.valueOf("2026-04-06"),
						jsonObject.toString(), jsonArray.toString(), 1},
				insertSql.toParameters());
	}

	@CsvSource({"H2", "null"})
	@ParameterizedTest
	void testToSql_other(String str) {
		var product = "null".equals(str) ? null : DatabaseProduct.getProduct(str);
		Assertions.assertThrows(IllegalArgumentException.class,
				() -> new InsertOrUpdateSql("auth_user", product),
				"auth_user 数据库不支持 Insert Conflict Update 语法");
	}

	private void addValue(InsertOrUpdateSql insertSql) {
		insertSql.addValue(true, "id", 1L);
		insertSql.addValue( "name", "blue");
		insertSql.addValue( true, "status", 0);
		insertSql.addValue( "birthday", date);
		insertSql.addValue("jsonObject", jsonObject);
		insertSql.addValue("jsonArray", jsonArray);
		insertSql.addValue("operation", Operation.ADD);
		insertSql.addExpressionValue(true, "update_time", "NOW()");
	}

	private void addSet(InsertOrUpdateSql insertSql) {
		insertSql.addSet(true, "name");
		insertSql.addSet(true, "status");
		insertSql.addSet( true, "birthday");
		insertSql.addSet(true, "jsonObject");
		insertSql.addSet(true, "jsonArray");
		insertSql.addSet(true, "operation");
		insertSql.addExpressionSet(DatabaseProduct.MYSQL, true, "update_time=NOW()");
		insertSql.addExpressionSet(DatabaseProduct.POSTGRESQL, true, "update_time=NOW()");
	}

	@Test
	void testToSql_invalid() {
		var insertSql = new InsertOrUpdateSql("auth_user", DatabaseProduct.MYSQL);
		insertSql.addValue(false, "id", 1L);
		insertSql.addValue( "name", "");
		insertSql.addValue( false, "status", 0);
		insertSql.addValue( "birthday", null);
		insertSql.addExpressionValue(false, "update_time", "NOW()");
		insertSql.addSet(false, "name");
		insertSql.addSet(false, "status");
		insertSql.addSet( false, "birthday");
		insertSql.addExpressionSet(DatabaseProduct.MYSQL, false, "update_time=NOW()");
		Assertions.assertFalse(insertSql.isValid());
		Assertions.assertEquals("INSERT INTO auth_user () VALUES () ON DUPLICATE KEY UPDATE ",
				insertSql.toSql());
		Assertions.assertArrayEquals(new Object[]{}, insertSql.toParameters());
	}
}
