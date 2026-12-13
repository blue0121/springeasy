package io.jutil.springeasy.spring.mq.dao;

import io.jutil.springeasy.core.util.jdbc.DatabaseInfo;
import io.jutil.springeasy.core.util.jdbc.InsertSql;
import io.jutil.springeasy.core.util.jdbc.JdbcDataType;
import io.jutil.springeasy.core.util.jdbc.QuerySql;
import io.jutil.springeasy.spring.jdbc.BaseDao;
import io.jutil.springeasy.spring.jdbc.BaseRowMapper;
import io.jutil.springeasy.spring.jdbc.LongIdGenerator;
import io.jutil.springeasy.spring.mq.entity.DeadLetter;
import lombok.extern.slf4j.Slf4j;
import org.jspecify.annotations.NonNull;
import org.springframework.jdbc.core.JdbcTemplate;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Map;

/**
 * @author Jin Zheng
 * @since 2026-11-29
 */
@Slf4j
public class DeadLetterDao extends BaseDao {
	public static final String TABLE = "mq_dead_letter";
	public static final Map<String, String> SORT_FILED_MAP =
			Map.of("id", "e.id", "createTime", "e.create_time");

	private final DeadLetterRowMapper rowMapper = new DeadLetterRowMapper();

	public DeadLetterDao(JdbcTemplate jdbcTemplate, DatabaseInfo databaseInfo,
	                     JdbcDataType jdbcDataType) {
		super(jdbcTemplate, databaseInfo, jdbcDataType);
	}

	public int insertOne(@NonNull DeadLetter entity) {
		entity.setId(LongIdGenerator.nextId());
		var insertSql = new InsertSql(TABLE, product);
		insertSql.addValue(true, "id", entity.getId());
		insertSql.addValue(true, "message_id", entity.getMessageId());
		insertSql.addValue("subscription_id", entity.getSubscriptionId());
		insertSql.addValue("consumer_group", entity.getConsumerGroup());
		insertSql.addValue("topic", entity.getTopic());
		insertSql.addValue("content", entity.getContent());
		insertSql.addValue("create_time", entity.getCreateTime());
		return this.execute(insertSql);
	}

	public DeadLetter selectOne(long id) {
		var querySql = new QuerySql(SORT_FILED_MAP);
		querySql.add("SELECT * FROM " + TABLE);
		querySql.where(true, "id=?", id);
		querySql.setLimit(1);
		return this.queryOne(querySql, rowMapper);
	}

	public static class DeadLetterRowMapper extends BaseRowMapper<DeadLetter> {
		@Override
		public @NonNull DeadLetter mapRow(@NonNull ResultSet rs, int rowNum) throws SQLException {
			var entity = new DeadLetter();
			entity.setId(this.getLong(rs, "id"));
			entity.setMessageId(this.getLong(rs, "message_id"));
			entity.setSubscriptionId(this.getLong(rs, "subscription_id"));
			entity.setTopic(this.getString(rs, "topic"));
			entity.setConsumerGroup(this.getString(rs, "consumer_group"));
			entity.setContent(this.getString(rs, "content"));
			entity.setCreateTime(this.getLocalDateTime(rs, "create_time"));
			return entity;
		}
	}
}
