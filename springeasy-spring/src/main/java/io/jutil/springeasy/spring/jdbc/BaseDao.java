package io.jutil.springeasy.spring.jdbc;

import io.jutil.springeasy.core.util.jdbc.DatabaseInfo;
import io.jutil.springeasy.core.util.jdbc.DatabaseProduct;
import io.jutil.springeasy.core.util.jdbc.JdbcDataType;
import io.jutil.springeasy.core.util.jdbc.SqlSnippet;
import lombok.extern.slf4j.Slf4j;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;

import java.util.Arrays;
import java.util.List;

/**
 * @author Jin Zheng
 * @since 2026-05-03
 */
@Slf4j
public abstract class BaseDao {
	protected final JdbcTemplate jdbcTemplate;
	protected final DatabaseProduct product;
	protected final JdbcDataType jdbcDataType;

	protected BaseDao(JdbcTemplate jdbcTemplate, DatabaseInfo databaseInfo,
	                  JdbcDataType jdbcDataType) {
		this.jdbcTemplate = jdbcTemplate;
		this.product = databaseInfo.product();
		this.jdbcDataType = jdbcDataType;
	}

	protected int execute(SqlSnippet snippet) {
		var sql = snippet.toSql();
		var parameters = snippet.toParameters();
		if (log.isDebugEnabled()) {
			log.debug("SQL: {}, parameters: {}", sql, Arrays.toString(parameters));
		}
		return jdbcTemplate.update(sql, parameters);
	}

	protected <T> List<T> queryList(SqlSnippet snippet, RowMapper<T> rowMapper) {
		var sql = snippet.toSql();
		var parameters = snippet.toParameters();
		if (log.isDebugEnabled()) {
			log.debug("SQL: {}, parameters: {}", sql, Arrays.toString(parameters));
		}
		return jdbcTemplate.query(sql, rowMapper, parameters);
	}

	protected <T> T queryOne(SqlSnippet snippet, RowMapper<T> rowMapper) {
		var list = this.queryList(snippet, rowMapper);
		if (list.isEmpty()) {
			return null;
		}
		return list.getFirst();
	}

	protected List<String> queryStringList(SqlSnippet snippet) {
		return this.queryForList(snippet, String.class);
	}

	protected List<Long> queryLongList(SqlSnippet snippet) {
		return this.queryForList(snippet, Long.class);
	}

	protected List<Integer> queryIntList(SqlSnippet snippet) {
		return this.queryForList(snippet, Integer.class);
	}

	private <T> List<T> queryForList(SqlSnippet snippet, Class<T> clazz) {
		var sql = snippet.toSql();
		var parameters = snippet.toParameters();
		if (log.isDebugEnabled()) {
			log.debug("SQL: {}, parameters: {}", sql, Arrays.toString(parameters));
		}
		return jdbcTemplate.queryForList(sql, clazz, parameters);
	}

	protected String queryString(SqlSnippet snippet) {
		var list = this.queryStringList(snippet);
		if (list.isEmpty()) {
			return null;
		}
		return list.getFirst();
	}

	protected long queryLong(SqlSnippet snippet) {
		var list = this.queryLongList(snippet);
		if (list.isEmpty()) {
			return 0L;
		}
		var count = list.getFirst();
		return count == null ? 0L : count;
	}

	protected int queryInt(SqlSnippet snippet) {
		var list = this.queryIntList(snippet);
		if (list.isEmpty()) {
			return 0;
		}
		var count = list.getFirst();
		return count == null ? 0 : count;
	}
}
