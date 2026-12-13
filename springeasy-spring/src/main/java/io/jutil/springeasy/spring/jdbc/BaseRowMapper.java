package io.jutil.springeasy.spring.jdbc;

import com.alibaba.fastjson2.JSONArray;
import com.alibaba.fastjson2.JSONObject;
import io.jutil.springeasy.core.codec.json.Dict;
import jakarta.validation.constraints.NotNull;
import lombok.extern.slf4j.Slf4j;
import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;
import org.springframework.jdbc.core.RowMapper;

import java.math.BigDecimal;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;

/**
 * @author Jin Zheng
 * @since 2026-05-03
 */
@Slf4j
public abstract class BaseRowMapper<T> implements RowMapper<T> {
	private static final ConcurrentMap<Class<? extends Enum<?>>, Map<Integer, Enum<?>>> ENUM_MAP
			= new ConcurrentHashMap<>();
	private volatile Set<String> columnSet;


	protected @Nullable String getString(@NonNull ResultSet rs, @NonNull String column)
			throws SQLException {
		if (this.notExistColumn(rs, column)) {
			return null;
		}
		return rs.getString(column);
	}

	protected int getInt(@NonNull ResultSet rs, @NonNull String column) throws SQLException {
		if (this.notExistColumn(rs, column)) {
			return 0;
		}
		return rs.getInt(column);
	}

	protected long getLong(@NonNull ResultSet rs, @NonNull String column) throws SQLException {
		if (this.notExistColumn(rs, column)) {
			return 0;
		}
		return rs.getLong(column);
	}

	protected @NotNull BigDecimal getBigDecimal(@NonNull ResultSet rs, @NonNull String column)
			throws SQLException {
		if (this.notExistColumn(rs, column)) {
			return BigDecimal.ZERO;
		}
		return rs.getBigDecimal(column);
	}

	protected @Nullable LocalDate getLocalDate(@NonNull ResultSet rs, @NonNull String column)
			throws SQLException {
		if (this.notExistColumn(rs, column)) {
			return null;
		}
		var date = rs.getDate(column);
		if (date == null) {
			return null;
		}
		return date.toLocalDate();
	}

	protected @Nullable LocalTime getLocalTime(@NonNull ResultSet rs, @NonNull String column)
			throws SQLException {
		if (this.notExistColumn(rs, column)) {
			return null;
		}
		var date = rs.getTime(column);
		if (date == null) {
			return null;
		}
		return date.toLocalTime();
	}

	protected @Nullable LocalDateTime getLocalDateTime(@NonNull ResultSet rs,
	                                                   @NonNull String column) throws SQLException {
		if (this.notExistColumn(rs, column)) {
			return null;
		}
		var date = rs.getTimestamp(column);
		if (date == null) {
			return null;
		}
		return date.toLocalDateTime();
	}

	@SuppressWarnings("unchecked")
	public @Nullable <E extends Enum<?>> E getDict(@NonNull ResultSet rs, @NonNull String column,
	                                               @NonNull Class<E> clazz) throws SQLException {
		if (this.notExistColumn(rs, column)) {
			return null;
		}

		var code = rs.getInt(column);
		if (rs.wasNull()) {
			return null;
		}
		var map = ENUM_MAP.computeIfAbsent(clazz, k -> {
			var values = clazz.getEnumConstants();
			Map<Integer, Enum<?>> m = new HashMap<>();
			for (var value : values) {
				if (value instanceof Dict dict) {
					m.put(dict.getCode(), value);
				}
			}
			log.info("初始化 Dict: {}", clazz.getName());
			return m;
		});
		return (E) map.get(code);
	}

	public @Nullable JSONObject getJsonObject(@NonNull ResultSet rs, @NonNull String column)
			throws SQLException {
		if (this.notExistColumn(rs, column)) {
			return null;
		}
		var json = rs.getString(column);
		if (json == null) {
			return null;
		}
		return JSONObject.parseObject(json);
	}

	public @Nullable JSONArray getJsonArray(@NonNull ResultSet rs, @NonNull String column)
			throws SQLException {
		if (this.notExistColumn(rs, column)) {
			return null;
		}
		var json = rs.getString(column);
		if (json == null) {
			return null;
		}
		return JSONArray.parseArray(json);
	}

	protected boolean notExistColumn(@NonNull ResultSet rs, @NonNull String column)
			throws SQLException {
		if (columnSet == null) {
			synchronized (this) {
				if (columnSet == null) {
					Set<String> tmpSet = new HashSet<>();
					var metadata = rs.getMetaData();
					for (int i = 1; i <= metadata.getColumnCount(); i++) {
						tmpSet.add(metadata.getColumnName(i));
					}
					if (log.isDebugEnabled()) {
						log.debug("ResultSet columns: {}", tmpSet);
					}
					columnSet = tmpSet;
				}
			}
		}

		return !columnSet.contains(column);
	}

}
