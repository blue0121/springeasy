package io.jutil.springeasy.core.util.jdbc;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

/**
 * @author Jin Zheng
 * @since 2026-04-08
 */
class DeleteSqlTest {

	@Test
	void testToSql() {
		var deleteSql = new DeleteSql("auth_user");
		deleteSql.where(true,"status=?", 0);
		Assertions.assertTrue(deleteSql.isValid());
		Assertions.assertEquals("""
				DELETE FROM auth_user WHERE status=?""", deleteSql.toSql());
		Assertions.assertArrayEquals(new Object[]{0}, deleteSql.toParameters());
	}

	@Test
	void testToSql_invalid() {
		var deleteSql = new DeleteSql("auth_user");
		deleteSql.where(false,"status=?", 0);
		Assertions.assertFalse(deleteSql.isValid());
		Assertions.assertEquals("DELETE FROM auth_user", deleteSql.toSql());
		Assertions.assertArrayEquals(new Object[]{}, deleteSql.toParameters());
	}
}
