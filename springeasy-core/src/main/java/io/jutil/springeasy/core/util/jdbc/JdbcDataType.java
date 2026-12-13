package io.jutil.springeasy.core.util.jdbc;

import com.alibaba.fastjson2.JSONArray;
import com.alibaba.fastjson2.JSONObject;
import io.jutil.springeasy.core.codec.json.Dict;
import lombok.extern.slf4j.Slf4j;
import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;

import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.sql.Time;
import java.sql.Timestamp;
import java.sql.Types;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

/**
 * @author Jin Zheng
 * @since 2026-04-06
 */
@Slf4j
public class JdbcDataType {
	private final DatabaseProduct product;

	public JdbcDataType(@NonNull DatabaseProduct product) {
		this.product = product;
	}

	public void setObject(@NonNull PreparedStatement ps, int i, @Nullable Object value) throws SQLException {
		if (value == null) {
			return;
		}
		switch (value) {
			case LocalDate date -> ps.setDate(i, Date.valueOf(date));
			case LocalTime time -> ps.setTime(i, Time.valueOf(time));
			case LocalDateTime dateTime -> ps.setTimestamp(i, Timestamp.valueOf(dateTime));
			case Date date -> ps.setDate(i, date);
			case Time time -> ps.setTime(i, time);
			case Timestamp timestamp -> ps.setTimestamp(i,timestamp);
			case Dict dict -> ps.setInt(i, dict.getCode());
			case JSONObject object -> this.setJson(ps, i, object.toString());
			case JSONArray array -> this.setJson(ps, i, array.toString());
			default -> ps.setObject(i, value);
		}
	}

	private void setJson(PreparedStatement ps, int i, String json) throws SQLException {
		if (product == DatabaseProduct.POSTGRESQL) {
			ps.setObject(i, json, Types.OTHER);
		} else {
			ps.setString(i, json);
		}
	}
}
