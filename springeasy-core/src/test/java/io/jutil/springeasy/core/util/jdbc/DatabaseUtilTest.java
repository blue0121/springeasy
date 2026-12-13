package io.jutil.springeasy.core.util.jdbc;

import org.h2.jdbcx.JdbcDataSource;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import javax.sql.DataSource;

/**
 * @author Jin Zheng
 * @since 2026-04-12
 */
class DatabaseUtilTest {
	private DataSource dataSource;

	@BeforeEach
	void beforeEach() {
		var ds = new JdbcDataSource();
		ds.setURL("jdbc:h2:mem:test");
		ds.setUser("sa");
		ds.setPassword("");
		dataSource = ds;
	}

	@Test
	void testGetDatabaseInfo() {
		var databaseInfo = DatabaseUtil.getDatabaseInfo(dataSource);
		Assertions.assertNotNull(databaseInfo);
		Assertions.assertEquals(DatabaseProduct.H2, databaseInfo.product());
	}
}
