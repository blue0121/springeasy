package io.jutil.springeasy.core.mutex.db;

import io.jutil.springeasy.core.util.AssertUtil;
import io.jutil.springeasy.core.util.DateUtil;
import io.jutil.springeasy.core.util.StringUtil;
import io.jutil.springeasy.core.util.jdbc.DatabaseProduct;
import io.jutil.springeasy.core.util.jdbc.DatabaseUtil;
import io.jutil.springeasy.core.util.jdbc.InsertSql;
import io.jutil.springeasy.core.util.jdbc.Jdbc;
import lombok.extern.slf4j.Slf4j;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.text.MessageFormat;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

/**
 * @author Jin Zheng
 * @since 2024-02-19
 */
@Slf4j
class SqlExecutor {
	public static final int STOPPED = 0;
	public static final int RUNNING = 1;

	private static final String MYSQL = """
			CREATE TABLE IF NOT EXISTS {0} (
                job_id                      varchar(50)        primary key,
                instance_id                 varchar(40)        not null,
                status                      tinyint            not null,
                expire_time                 datetime           not null
            )""";
	private static final String POSTGRESQL = """
			CREATE TABLE IF NOT EXISTS {0} (
                job_id                      varchar(50)        primary key,
                instance_id                 varchar(40)        not null,
                status                      int2               not null,
                expire_time                 timestamp(0)       not null
            )""";

	private final DataSource dataSource;
	private final String table;
	private final DatabaseProduct databaseProduct;

	SqlExecutor(DataSource dataSource, String table) {
		AssertUtil.notNull(dataSource, "DataSource");
		AssertUtil.notEmpty(table, "Table");
		this.dataSource = dataSource;
		this.table = table;
		this.databaseProduct = DatabaseUtil.getDatabaseInfo(dataSource).product();
	}

	void createTable() {
		String sql = null;
		if (databaseProduct == DatabaseProduct.MYSQL) {
			sql = MessageFormat.format(MYSQL, table);
		} else {
			sql = MessageFormat.format(POSTGRESQL, table);
		}
		this.update(sql);
		log.info("Initialize table: {}", table);
	}

	void init(String jobId, String instanceId) {
		var insertSql = new InsertSql(table, databaseProduct);
		insertSql.addValue("job_id", jobId);
		insertSql.addValue("instance_id", instanceId);
		insertSql.addValue("status", STOPPED);
		insertSql.addValue("expire_time", DateUtil.now());
		try {
			var rs = this.update(insertSql.toSql(), insertSql.toParameters());
			log.debug("Init mutex, jobId: {}, instanceId: {}, result: {}", jobId, instanceId, rs > 0);
		} catch (Exception e) {
			log.warn("Job exists, id: {}, error: {}", jobId, e.getMessage());
		}
	}

	boolean canStart(String jobId, String instanceId, LocalDateTime expireTime) {
		var query = MessageFormat.format("""
                select instance_id from {0} where job_id=? and \
                 ((instance_id=? and status=?) or expire_time<?)""", table);

		var update = MessageFormat.format("""
                update {0} set instance_id=?, expire_time=?, status=? \
                 where job_id=? and instance_id=?""", table);

		var now = DateUtil.now();
		var oldInstanceId = this.query(query, jobId, instanceId, STOPPED,
				now);
		if (oldInstanceId == null || oldInstanceId.isEmpty()) {
			return false;
		}

		int rs = this.update(update, instanceId, expireTime, RUNNING,
				jobId, oldInstanceId);
		return rs > 0;
	}

	void finish(String jobId) {
		var sql = MessageFormat.format("""
                update {0} set status=? \
                 where job_id=? and status=?""", table);
		this.update(sql, STOPPED, jobId, RUNNING);
	}

	void renew(Collection<String> jobIds, String instanceId, LocalDateTime expireTime) {
		if (jobIds == null || jobIds.isEmpty()) {
			return;
		}

		var sql = MessageFormat.format("""
                update {0} set expire_time=? \
                 where job_id in ({1}) and instance_id=?""",
				table, StringUtil.repeat("?", jobIds.size(), ","));
		List<Object> paramList = new ArrayList<>();
		paramList.add(expireTime);
		paramList.addAll(jobIds);
		paramList.add(instanceId);
		this.update(sql, paramList.toArray());
	}

	void delete(String jobId) {
		var sql = MessageFormat.format("delete from {0} where job_id=?", table);
		this.update(sql, jobId);
	}

	private int update(String sql, Object...args) {
		Connection conn = null;
		PreparedStatement statement = null;
		try {
			conn = dataSource.getConnection();
			statement = conn.prepareStatement(sql);
			this.setArgs(statement, args);
			return statement.executeUpdate();
		} catch (SQLException e) {
			throw new IllegalArgumentException(e);
		} finally {
			Jdbc.close(null, statement, conn);
		}
	}

	private String query(String sql, Object...args) {
		Connection conn = null;
		PreparedStatement statement = null;
		ResultSet resultSet = null;
		try {
			conn = dataSource.getConnection();
			statement = conn.prepareStatement(sql);
			this.setArgs(statement, args);
			resultSet = statement.executeQuery();
			if (resultSet.next()) {
				return resultSet.getString(1);
			}
			return null;
		} catch (SQLException e) {
			throw new IllegalArgumentException(e);
		} finally {
			Jdbc.close(resultSet, statement, conn);
		}
	}

	private void setArgs(PreparedStatement statement, Object ...args) throws SQLException {
		if (args != null && args.length > 0) {
			int i = 1;
			for (var arg : args) {
				statement.setObject(i, arg);
				i++;
			}
		}
	}
}
