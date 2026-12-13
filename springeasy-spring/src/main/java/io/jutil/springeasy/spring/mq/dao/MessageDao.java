package io.jutil.springeasy.spring.mq.dao;

import io.jutil.springeasy.core.collection.Sort;
import io.jutil.springeasy.core.mq.ConsumerTopic;
import io.jutil.springeasy.core.util.DateUtil;
import io.jutil.springeasy.core.util.jdbc.DatabaseInfo;
import io.jutil.springeasy.core.util.jdbc.DeleteSql;
import io.jutil.springeasy.core.util.jdbc.InsertSql;
import io.jutil.springeasy.core.util.jdbc.JdbcDataType;
import io.jutil.springeasy.core.util.jdbc.QuerySql;
import io.jutil.springeasy.spring.jdbc.BaseDao;
import io.jutil.springeasy.spring.jdbc.BaseRowMapper;
import io.jutil.springeasy.spring.jdbc.JdbcBatchUpdate;
import io.jutil.springeasy.spring.jdbc.LongIdGenerator;
import io.jutil.springeasy.spring.mq.entity.Message;
import lombok.extern.slf4j.Slf4j;
import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;
import org.springframework.jdbc.core.JdbcTemplate;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.Collection;
import java.util.List;
import java.util.Map;

/**
 * @author Jin Zheng
 * @since 2026-08-15
 */
@Slf4j
public class MessageDao extends BaseDao {
	public static final String TABLE = "mq_message";
	public static final Map<String, String> SORT_FILED_MAP =
			Map.of("id", "e.id", "availableTime", "e.available_time");

	private final MessageRowMapper rowMapper = new MessageRowMapper();

	public MessageDao(JdbcTemplate jdbcTemplate, DatabaseInfo databaseInfo,
	                  JdbcDataType jdbcDataType) {
		super(jdbcTemplate, databaseInfo, jdbcDataType);
	}

	public int insertOne(@NonNull Message entity) {
		entity.setId(LongIdGenerator.nextId());
		entity.setCreateTime(DateUtil.now());
		var insertSql = new InsertSql(TABLE, product);
		insertSql.addValue(true, "id", entity.getId());
		insertSql.addValue("topic", entity.getTopic());
		insertSql.addValue("content", entity.getContent());
		insertSql.addValue("create_time", entity.getCreateTime());
		insertSql.addValue("available_time", entity.getAvailableTime());
		return this.execute(insertSql);
	}

	public int insertList(@Nullable Collection<Message> entityList) {
		if (entityList == null || entityList.isEmpty()) {
			return 0;
		}
		var now = DateUtil.now();
		var sql = "INSERT INTO " + TABLE + """
				(id, topic, content, create_time, available_time) \
				VALUES (?, ?, ?, ?, ?)""";
		return JdbcBatchUpdate.update(jdbcTemplate, sql, entityList, (ps, entity) -> {
			entity.setId(LongIdGenerator.nextId());
			entity.setCreateTime(now);
			ps.setLong(1, entity.getId());
			ps.setString(2, entity.getTopic());
			ps.setString(3, entity.getContent());
			jdbcDataType.setObject(ps, 4, entity.getCreateTime());
			jdbcDataType.setObject(ps, 5, entity.getAvailableTime());
		});
	}

	public int purge(@NonNull LocalDateTime purgeTime) {
		var deleteSql = new DeleteSql(TABLE);
		deleteSql.where("available_time<?", purgeTime);
		return this.execute(deleteSql);
	}

	public Message selectOne(long id) {
		var querySql = new QuerySql(SORT_FILED_MAP);
		querySql.add("SELECT * FROM " + TABLE);
		querySql.where(true, "id=?", id);
		querySql.setLimit(1);
		return this.queryOne(querySql, rowMapper);
	}

	public List<Message> listReady(@NonNull ConsumerTopic topic, int size,
	                               @NonNull LocalDateTime startTime, @NonNull LocalDateTime endTime) {
		var querySql = new QuerySql(SORT_FILED_MAP);
		querySql.add("SELECT e.* FROM " + TABLE + " e");
		querySql.where("e.topic=?", topic.getTopic());
		querySql.where("e.available_time>=?", startTime);
		querySql.where("e.available_time<=?", endTime);
		querySql.where("NOT EXISTS (SELECT 1 FROM mq_subscription s WHERE s.message_id=e.id AND s.consumer_group=?)", topic.getGroup());
		querySql.setSort(new Sort("availableTime", Sort.Direction.ASC));
		querySql.setLimit(size);
		return this.queryList(querySql, rowMapper);
	}

	public static class MessageRowMapper extends BaseRowMapper<Message> {
		@Override
		public @NonNull Message mapRow(@NonNull ResultSet rs, int rowNum) throws SQLException {
			var entity = new Message();
			entity.setId(this.getLong(rs, "id"));
			entity.setTopic(this.getString(rs, "topic"));
			entity.setContent(this.getString(rs, "content"));
			entity.setCreateTime(this.getLocalDateTime(rs, "create_time"));
			entity.setAvailableTime(this.getLocalDateTime(rs, "available_time"));
			return entity;
		}
	}
}
