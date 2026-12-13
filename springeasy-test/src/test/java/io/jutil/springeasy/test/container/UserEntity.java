package io.jutil.springeasy.test.container;

import lombok.Getter;
import lombok.Setter;
import org.springframework.jdbc.core.RowMapper;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDateTime;

/**
 * @author Jin Zheng
 * @since 2026-05-16
 */
@Getter
@Setter
public class UserEntity {
	public static final UserRowMapper ROW_MAPPER = new UserRowMapper();

	private int id;
	private String name;
	private LocalDateTime createTime;


	public static class UserRowMapper implements RowMapper<UserEntity> {
		@Override
		public UserEntity mapRow(ResultSet rs, int rowNum) throws SQLException {
			var entity = new UserEntity();
			entity.setId(rs.getInt("id"));
			entity.setName(rs.getString("name"));

			var createTime = rs.getTimestamp("create_time");
			if (createTime != null) {
				entity.setCreateTime(createTime.toLocalDateTime());
			}

			return entity;
		}
	}
}
