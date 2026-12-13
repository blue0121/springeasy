package io.jutil.springeasy.core.util.jdbc;

import com.alibaba.fastjson2.JSONArray;
import com.alibaba.fastjson2.JSONObject;

import java.util.ArrayList;
import java.util.List;

/**
 * @author Jin Zheng
 * @since 2026-04-18
 */
class UpdateSqlSnippet {
	final DatabaseProduct product;
	final List<String> setList = new ArrayList<>();
	final List<Object> paramList = new ArrayList<>();

	UpdateSqlSnippet(DatabaseProduct product) {
		this.product = product;
	}

	public void addExpressionSet(boolean condition, String expression) {
		if (!condition) {
			return;
		}
		setList.add(expression);
	}

	public void addSet(String column, String param) {
		if (param == null || param.isBlank()) {
			return;
		}
		setList.add(column + SqlConst.EQUAL);
		paramList.add(param);
	}

	public void addSet(boolean condition, String column, int param) {
		if (!condition) {
			return;
		}
		setList.add(column + SqlConst.EQUAL);
		paramList.add(param);
	}

	public void addSet(boolean condition, String column, long param) {
		if (!condition) {
			return;
		}
		setList.add(column + SqlConst.EQUAL);
		paramList.add(param);
	}

	public void addSet(String column, Object param) {
		if (param == null) {
			return;
		}
		if ((param instanceof JSONObject || param instanceof JSONArray)
				&& product == DatabaseProduct.POSTGRESQL) {
			setList.add(column + SqlConst.EQUAL_JSONB);
		} else {
			setList.add(column + SqlConst.EQUAL);
		}
		SqlConst.addParam(paramList, param);
	}

}
