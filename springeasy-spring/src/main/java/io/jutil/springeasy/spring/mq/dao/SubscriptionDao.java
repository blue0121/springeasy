package io.jutil.springeasy.spring.mq.dao;

import io.jutil.springeasy.core.collection.Sort;
import io.jutil.springeasy.core.mq.ConsumerTopic;
import io.jutil.springeasy.core.util.jdbc.DatabaseInfo;
import io.jutil.springeasy.core.util.jdbc.InsertSql;
import io.jutil.springeasy.core.util.jdbc.JdbcDataType;
import io.jutil.springeasy.core.util.jdbc.QuerySql;
import io.jutil.springeasy.core.util.jdbc.UpdateSql;
import io.jutil.springeasy.spring.jdbc.BaseDao;
import io.jutil.springeasy.spring.jdbc.BaseRowMapper;
import io.jutil.springeasy.spring.jdbc.LongIdGenerator;
import io.jutil.springeasy.spring.mq.entity.Status;
import io.jutil.springeasy.spring.mq.entity.Subscription;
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
 * @since 2026-08-16
 */
@Slf4j
public class SubscriptionDao extends BaseDao {
	public static final String TABLE = "mq_subscription";
	public static final Map<String, String> SORT_FILED_MAP =
			Map.of("id", "e.id", "expireTime", "e.expire_time",
					"nextRetryTime", "e.next_retry_time");

	private final SubscriptionRowMapper rowMapper = new SubscriptionRowMapper();
	private final SubscriptionRowMapper withMessageRowMapper = new SubscriptionRowMapper();

	public SubscriptionDao(JdbcTemplate jdbcTemplate, DatabaseInfo databaseInfo,
	                          JdbcDataType jdbcDataType) {
		super(jdbcTemplate, databaseInfo, jdbcDataType);
	}

	public int insertOne(@NonNull Subscription entity) {
		entity.setId(LongIdGenerator.nextId());
		var insertSql = new InsertSql(TABLE, product);
		insertSql.addValue(true, "id", entity.getId());
		insertSql.addValue(true, "message_id", entity.getMessageId());
		insertSql.addValue("consumer_group", entity.getConsumerGroup());
		insertSql.addValue("consumer_id", entity.getConsumerId());
		insertSql.addValue("status", entity.getStatus());
		insertSql.addValue(true, "retry_count", entity.getRetryCount());
		insertSql.addValue("create_time", entity.getCreateTime());
		insertSql.addValue("expire_time", entity.getExpireTime());
		insertSql.addValue("next_retry_time", entity.getNextRetryTime());
		return this.execute(insertSql);
	}

	public Subscription selectOne(long id) {
		var querySql = new QuerySql(SORT_FILED_MAP);
		querySql.add("SELECT * FROM " + TABLE);
		querySql.where(true, "id=?", id);
		querySql.setLimit(1);
		return this.queryOne(querySql, rowMapper);
	}

	public List<Subscription> listInFlight(@NonNull ConsumerTopic topic, int size,
	                                       @NonNull LocalDateTime expireTime) {
		var querySql = new QuerySql(SORT_FILED_MAP);
		querySql.add("""
				SELECT e.*, m.topic, m.content FROM mq_subscription e \
				INNER JOIN mq_message m ON m.id=e.message_id""");
		querySql.where("m.topic=?", topic.getTopic());
		querySql.where("e.consumer_group=?", topic.getGroup());
		querySql.where("e.status=?", Status.INFLIGHT);
		querySql.where("e.expire_time<?", expireTime);
		querySql.setSort(new Sort("expireTime", Sort.Direction.ASC));
		querySql.setLimit(size);
		return this.queryList(querySql, withMessageRowMapper);
	}

	public List<Subscription> listFailed(@NonNull ConsumerTopic topic, int size,
	                                     @NonNull LocalDateTime expireTime) {
		var querySql = new QuerySql(SORT_FILED_MAP);
		querySql.add("""
				SELECT e.*, m.topic, m.content FROM mq_subscription e \
				INNER JOIN mq_message m ON m.id=e.message_id""");
		querySql.where("m.topic=?", topic.getTopic());
		querySql.where("e.consumer_group=?", topic.getGroup());
		querySql.where("e.status=?", Status.FAILED);
		querySql.where("e.next_retry_time<?", expireTime);
		querySql.setSort(new Sort("nextRetryTime", Sort.Direction.ASC));
		querySql.setLimit(size);
		return this.queryList(querySql, withMessageRowMapper);
	}

	public boolean canDeliver(long id, @NonNull String newConsumerId, @NonNull String oldConsumerId,
	                          @NonNull LocalDateTime expireTime) {
		var updateSql = new UpdateSql(TABLE, product);
		updateSql.addSet("expire_time", expireTime);
		updateSql.addSet("consumer_id", newConsumerId);
		updateSql.addSet("status", Status.INFLIGHT);
		updateSql.where("id=?", id);
		updateSql.where("consumer_id=?", oldConsumerId);
		return this.execute(updateSql) > 0;
	}

	public int updateExpireTime(@NonNull Collection<Long> idList, @NonNull String consumerId,
	                            @NonNull LocalDateTime expireTime) {
		var updateSql = new UpdateSql(TABLE, product);
		updateSql.addSet("expire_time", expireTime);
		updateSql.where("id IN (?)", idList);
		updateSql.where("consumer_id=?", consumerId);
		updateSql.where("status=?", Status.INFLIGHT);
		return this.execute(updateSql);
	}

	public int finish(long id, @NonNull String consumerId, @NonNull Status status,
	                  @Nullable LocalDateTime nextRetryTime) {
		var updateSql = new UpdateSql(TABLE, product);
		updateSql.addSet("status", status);
		updateSql.addSet("next_retry_time", nextRetryTime);
		updateSql.addExpressionSet(status == Status.FAILED, "retry_count=retry_count+1");
		updateSql.where("id=?", id);
		updateSql.where("consumer_id=?", consumerId);
		updateSql.where("status=?", Status.INFLIGHT);
		return this.execute(updateSql);
	}

	public static class SubscriptionRowMapper extends BaseRowMapper<Subscription> {
		@Override
		public @NonNull Subscription mapRow(@NonNull ResultSet rs, int rowNum) throws SQLException {
			var entity = new Subscription();
			entity.setId(this.getLong(rs, "id"));
			entity.setMessageId(this.getLong(rs, "message_id"));
			entity.setConsumerGroup(this.getString(rs, "consumer_group"));
			entity.setConsumerId(this.getString(rs, "consumer_id"));
			entity.setStatus(this.getDict(rs, "status", Status.class));
			entity.setRetryCount(this.getInt(rs, "retry_count"));
			entity.setCreateTime(this.getLocalDateTime(rs, "create_time"));
			entity.setExpireTime(this.getLocalDateTime(rs, "expire_time"));
			entity.setNextRetryTime(this.getLocalDateTime(rs, "next_retry_time"));
			entity.setTopic(this.getString(rs, "topic"));
			entity.setContent(this.getString(rs, "content"));
			return entity;
		}
	}
}
