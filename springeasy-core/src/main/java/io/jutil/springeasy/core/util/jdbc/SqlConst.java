package io.jutil.springeasy.core.util.jdbc;

import com.alibaba.fastjson2.JSONArray;
import com.alibaba.fastjson2.JSONObject;
import io.jutil.springeasy.core.codec.json.Dict;
import org.jspecify.annotations.NonNull;

import java.sql.Date;
import java.sql.Time;
import java.sql.Timestamp;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.Collection;
import java.util.List;

/**
 * @author Jin Zheng
 * @since 2026-04-06
 */
class SqlConst {
	static final int INIT_SQL_LENGTH = 64;

	static final String WHERE = " WHERE ";
	static final String AND = " AND ";
	static final String COMMA = ",";
	static final String PLACEHOLDER = "?";
	static final String PLACEHOLDER_JSONB = "?::jsonb";
	static final String ORDER_BY = " ORDER BY ";
	static final String LIMIT = " LIMIT ";
	static final String OFFSET = " OFFSET ";
	static final String DELETE_FROM = "DELETE FROM ";
	static final String EQUAL = "=?";
	static final String EQUAL_JSONB = "=?::jsonb";
	static final String UPDATE = "UPDATE ";
	static final String SET = " SET ";
	static final String INSERT_INTO = "INSERT INTO ";
	static final String INSERT_IGNORE_INTO = "INSERT IGNORE INTO ";
	static final String INSERT_INTO_CONFLICT = " ON CONFLICT DO NOTHING";
	static final String INSERT_INTO_CONFLICT_UPDATE = " ON DUPLICATE KEY UPDATE ";
	static final String INSERT_INTO_CONFLICT_UPDATE_BEFORE = " ON CONFLICT (";
	static final String INSERT_INTO_CONFLICT_UPDATE_AFTER = ") DO UPDATE SET ";

	private SqlConst() {}

	static void addParam(List<Object> list, @NonNull Object param) {
		switch (param) {
			case LocalDate date -> list.add(Date.valueOf(date));
			case LocalTime time -> list.add(Time.valueOf(time));
			case LocalDateTime dateTime -> list.add(Timestamp.valueOf(dateTime));
			case Dict dict -> list.add(dict.getCode());
			case JSONObject object -> list.add(object.toString());
			case JSONArray array -> list.add(array.toString());
			default -> list.add(param);
		}
	}

	static void join(StringBuilder sql, Collection<String> list, String separator) {
		if (list == null || list.isEmpty()) {
			return;
		}

		String sep = separator == null ? "" : separator;
		for (var str : list) {
			sql.append(str).append(sep);
		}
		if (sql.length() > sep.length()) {
			sql.delete(sql.length() - sep.length(), sql.length());
		}
	}
}
