package io.jutil.springeasy.core.util.jdbc;

import java.util.ArrayList;
import java.util.List;

/**
 * @author Jin Zheng
 * @since 2026-04-06
 */
public class UpdateSql extends WhereSqlSnippet {
	private final String table;
	private final UpdateSqlSnippet sqlSnippet;

	public UpdateSql(String table, DatabaseProduct product) {
		this.table = table;
		this.sqlSnippet = new UpdateSqlSnippet(product);
	}

	public void addExpressionSet(boolean condition, String expression) {
		sqlSnippet.addExpressionSet(condition, expression);
	}

	public void addSet(String column, String param) {
		sqlSnippet.addSet(column, param);
	}

	public void addSet(boolean condition, String column, int param) {
		sqlSnippet.addSet(condition, column, param);
	}

	public void addSet(boolean condition, String column, long param) {
		sqlSnippet.addSet(condition, column, param);
	}

	public void addSet(String column, Object param) {
		sqlSnippet.addSet(column, param);
	}

	@Override
	public boolean isValid() {
		return !sqlSnippet.setList.isEmpty() && !whereList.isEmpty();
	}

	@Override
	public String toSql() {
		var sql = new StringBuilder(SqlConst.INIT_SQL_LENGTH);
		sql.append(SqlConst.UPDATE).append(table).append(SqlConst.SET);
		if (!sqlSnippet.setList.isEmpty()) {
			SqlConst.join(sql, sqlSnippet.setList, SqlConst.COMMA);
		}
		super.toSql(sql);
		return sql.toString();
	}

	@Override
	public Object[] toParameters() {
		var capacity = sqlSnippet.paramList.size() + super.paramList.size();
		List<Object> list = new ArrayList<>(capacity);
		list.addAll(sqlSnippet.paramList);
		list.addAll(super.paramList);
		return list.toArray();
	}
}
