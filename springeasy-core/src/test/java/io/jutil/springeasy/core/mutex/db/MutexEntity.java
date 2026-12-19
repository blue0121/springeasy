package io.jutil.springeasy.core.mutex.db;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.springframework.jdbc.core.RowMapper;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDateTime;

/**
 * @author Jin Zheng
 * @since 2026-12-19
 */
@Getter
@Setter
@NoArgsConstructor
public class MutexEntity {
	public static final MutexRowMapper ROW_MAPPER = new MutexRowMapper();

	private String jobId;
	private String instanceId;
	private int status;
	private LocalDateTime expireTime;


	public static class MutexRowMapper implements RowMapper<MutexEntity> {
		@Override
		public MutexEntity mapRow(ResultSet rs, int rowNum) throws SQLException {
			var entity = new MutexEntity();
			entity.jobId = rs.getString("job_id");
			entity.instanceId = rs.getString("instance_id");
			entity.status = rs.getInt("status");
			entity.expireTime = rs.getObject("expire_time", LocalDateTime.class);
			return entity;
		}
	}
}
