package io.jutil.springeasy.core.util.jdbc;

import io.jutil.springeasy.core.util.StringUtil;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

/**
 * @author Jin Zheng
 * @since 2026-04-07
 */
public class WhereSqlSnippet implements SqlSnippet {
	protected final List<String> whereList = new ArrayList<>();
	protected final List<Object> paramList = new ArrayList<>();

	public void where(String snippet, String param) {
		if (param == null || param.isBlank()) {
			return;
		}
		whereList.add(snippet);
		paramList.add(param);
	}

	public void where(String snippet, Collection<?> params) {
		if (params == null || params.isEmpty()) {
			return;
		}
		List<Object> notNullList = new ArrayList<>();
		for (var param : params) {
			if (param == null) {
				continue;
			}
			notNullList.add(param);
		}
		this.where(snippet, notNullList);
	}

	private void where(String snippet, List<Object> notNullList) {
		if (notNullList.isEmpty()) {
			return;
		}

		var placeHolderList = StringUtil.repeat(SqlConst.PLACEHOLDER, notNullList.size(), SqlConst.COMMA);
		whereList.add(snippet.replace(SqlConst.PLACEHOLDER, placeHolderList));
		for (var param : notNullList) {
			SqlConst.addParam(paramList, param);
		}
	}

	public void where(String snippet, Object...params) {
		if (params == null || params.length == 0) {
			return;
		}
		List<Object> notNullList = new ArrayList<>();
		for (var param : params) {
			if (param == null) {
				continue;
			}
			notNullList.add(param);
		}
		this.where(snippet, notNullList);
	}

	public void where(boolean condition, String snippet, int param) {
		if (!condition) {
			return;
		}
		whereList.add(snippet);
		paramList.add(param);
	}

	public void where(boolean condition, String snippet, long param) {
		if (!condition) {
			return;
		}
		whereList.add(snippet);
		paramList.add(param);
	}

	@Override
	public boolean isValid() {
		return !whereList.isEmpty();
	}

	protected void toSql(StringBuilder sql) {
		if (!whereList.isEmpty()) {
			sql.append(SqlConst.WHERE);
			SqlConst.join(sql, whereList, SqlConst.AND);
		}
	}

	@Override
	public String toSql() {
		var sql = new StringBuilder(SqlConst.INIT_SQL_LENGTH);
		this.toSql(sql);
		return sql.toString();
	}

	@Override
	public Object[] toParameters() {
		return paramList.toArray();
	}
}
