package io.jutil.springeasy.core.util.jdbc;

import com.alibaba.fastjson2.JSONArray;
import com.alibaba.fastjson2.JSONObject;

import java.util.ArrayList;
import java.util.List;

/**
 * @author Jin Zheng
 * @since 2026-04-18
 */
class InsertSqlSnippet {
	final DatabaseProduct product;
	final List<String> columnList = new ArrayList<>();
	final List<String> valueList = new ArrayList<>();
	final List<Object> paramList = new ArrayList<>();

	InsertSqlSnippet(DatabaseProduct product) {
		this.product = product;
	}

	void addExpressionValue(boolean condition, String column, String expression) {
		if (!condition) {
			return;
		}
		columnList.add(column);
		valueList.add(expression);
	}

	void addValue(String column, String param) {
		if (param == null || param.isBlank()) {
			return;
		}
		columnList.add(column);
		valueList.add(SqlConst.PLACEHOLDER);
		paramList.add(param);
	}

	void addValue(boolean condition, String column, int param) {
		if (!condition) {
			return;
		}
		columnList.add(column);
		valueList.add(SqlConst.PLACEHOLDER);
		paramList.add(param);
	}

	void addValue(boolean condition, String column, long param) {
		if (!condition) {
			return;
		}
		columnList.add(column);
		valueList.add(SqlConst.PLACEHOLDER);
		paramList.add(param);
	}

	void addValue(String column, Object param) {
		if (param == null) {
			return;
		}
		columnList.add(column);
		if ((param instanceof JSONObject || param instanceof JSONArray)
				&& product == DatabaseProduct.POSTGRESQL) {
			valueList.add(SqlConst.PLACEHOLDER_JSONB);
		} else {
			valueList.add(SqlConst.PLACEHOLDER);
		}
		SqlConst.addParam(paramList, param);
	}

	boolean isValid() {
		return !columnList.isEmpty() && !valueList.isEmpty();
	}

	void toSql(StringBuilder sql) {
		sql.append(" (");
		if (!columnList.isEmpty()) {
			SqlConst.join(sql, columnList, SqlConst.COMMA);
		}
		sql.append(") VALUES (");
		if (!valueList.isEmpty()) {
			SqlConst.join(sql, valueList, SqlConst.COMMA);
		}
		sql.append(")");
	}
}
