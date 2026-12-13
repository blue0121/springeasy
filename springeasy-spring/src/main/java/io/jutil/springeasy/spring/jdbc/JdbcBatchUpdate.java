package io.jutil.springeasy.spring.jdbc;

import lombok.extern.slf4j.Slf4j;
import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.ParameterizedPreparedStatementSetter;

import java.util.Collection;

/**
 * @author Jin Zheng
 * @since 2026-05-04
 */
@Slf4j
public class JdbcBatchUpdate {
	private static final int BATCH_SIZE = 100;

	public static <T> int update(@NonNull JdbcTemplate jdbcTemplate, @NonNull String sql,
	                             @Nullable Collection<T> list,
	                             @NonNull ParameterizedPreparedStatementSetter<T> psSetter) {
		if (list == null || list.isEmpty()) {
			return 0;
		}
		log.debug("SQL: {}", sql);
		var rs = jdbcTemplate.batchUpdate(sql, list, BATCH_SIZE, psSetter);
		int result = 0;
		for (var r1 : rs) {
			for (var r2 : r1) {
				result += r2;
			}
		}
		return result;
	}
}
