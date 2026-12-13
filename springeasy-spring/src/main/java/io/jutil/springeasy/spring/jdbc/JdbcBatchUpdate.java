package io.jutil.springeasy.spring.jdbc;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;
import org.springframework.jdbc.core.BatchPreparedStatementSetter;
import org.springframework.jdbc.core.JdbcTemplate;

import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

/**
 * @author Jin Zheng
 * @since 2026-05-04
 */
@Slf4j
public class JdbcBatchUpdate {
	private static final int BATCH_SIZE = 100;

	public static <T> int update(@NonNull JdbcTemplate jdbcTemplate, @NonNull String sql,
	                             @Nullable Collection<T> list,
	                             @NonNull PreparedStatementSetter<T> psSetter) {
		if (list == null || list.isEmpty()) {
			return 0;
		}
		log.debug("SQL: {}", sql);

		var iterator = list.iterator();
		int result = 0;
		while (iterator.hasNext()) {
			var batch = new ArrayList<T>(BATCH_SIZE);
			for (int i = 0; i < BATCH_SIZE && iterator.hasNext(); i++) {
				batch.add(iterator.next());
			}
			if (batch.isEmpty()) {
				break;
			}
			var agent = new BatchPreparedStatementSetterAgent<T>(batch, psSetter);
			var results = jdbcTemplate.batchUpdate(sql, agent);
			for (int r : results) {
				if (r > 0) {
					result += r;
				}
			}
		}
		return result;
	}

	@FunctionalInterface
	public interface PreparedStatementSetter<T> {
		void setValues(@NonNull PreparedStatement ps, @NonNull T argument) throws SQLException;
	}

	@RequiredArgsConstructor
	private static class BatchPreparedStatementSetterAgent<T> implements BatchPreparedStatementSetter {
		private final List<T> list;
		private final PreparedStatementSetter<T> setter;

		@Override
		public void setValues(@NonNull PreparedStatement ps, int i) throws SQLException {
			setter.setValues(ps, list.get(i));
		}

		@Override
		public int getBatchSize() {
			return list.size();
		}
	}
}
