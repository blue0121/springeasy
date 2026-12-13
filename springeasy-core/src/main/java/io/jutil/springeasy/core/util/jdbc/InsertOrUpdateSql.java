package io.jutil.springeasy.core.util.jdbc;

import io.jutil.springeasy.core.util.AssertUtil;

import java.util.ArrayList;
import java.util.List;

/**
 * @author Jin Zheng
 * @since 2026-04-18
 */
public class InsertOrUpdateSql implements SqlSnippet {
	private final String table;
	private final DatabaseProduct product;
	private final List<String> conflictList = new ArrayList<>();
	private final InsertSqlSnippet insertSqlSnippet;
	private final UpdateSqlSnippet updateSqlSnippet;

	public InsertOrUpdateSql(String table, DatabaseProduct product) {
		if (product == null || !product.supportInsertConflict()) {
			throw new IllegalArgumentException("{} 数据库不支持 Insert Conflict Update 语法");
		}
		this.table = table;
		this.product = product;
		this.insertSqlSnippet = new InsertSqlSnippet(product);
		this.updateSqlSnippet = new UpdateSqlSnippet(product);
	}

	public void addConflict(String column) {
		conflictList.add(column);
	}

	public void addExpressionValue(boolean condition, String column, String expression) {
		insertSqlSnippet.addExpressionValue(condition, column, expression);
	}

	public void addValue(String column, String param) {
		insertSqlSnippet.addValue(column, param);
	}

	public void addValue(boolean condition, String column, int param) {
		insertSqlSnippet.addValue(condition, column, param);
	}

	public void addValue(boolean condition, String column, long param) {
		insertSqlSnippet.addValue(condition, column, param);
	}

	public void addValue(String column, Object param) {
		insertSqlSnippet.addValue(column, param);
	}

	public void addExpressionSet(DatabaseProduct product, boolean condition, String expression) {
		if (product != null && product == this.product) {
			updateSqlSnippet.addExpressionSet(condition, expression);
		}
	}

	public void addSet(boolean condition, String column) {
		if (product == DatabaseProduct.MYSQL) {
			var expression = column + "=VALUES(" + column + ")";
			updateSqlSnippet.addExpressionSet(condition, expression);
		} else if (product == DatabaseProduct.POSTGRESQL) {
			var expression = column + "=EXCLUDED." + column;
			updateSqlSnippet.addExpressionSet(condition, expression);
		}
	}

	@Override
	public boolean isValid() {
		return insertSqlSnippet.isValid() && !updateSqlSnippet.setList.isEmpty();
	}

	@Override
	public String toSql() {
		var sql = new StringBuilder(SqlConst.INIT_SQL_LENGTH);
		sql.append(SqlConst.INSERT_INTO).append(table);
		insertSqlSnippet.toSql(sql);
		this.addConflictUpdate(sql);
		SqlConst.join(sql, updateSqlSnippet.setList, SqlConst.COMMA);
		return sql.toString();
	}

	private void addConflictUpdate(StringBuilder sql) {
		if (product == DatabaseProduct.MYSQL) {
			sql.append(SqlConst.INSERT_INTO_CONFLICT_UPDATE);
		} else if (product == DatabaseProduct.POSTGRESQL) {
			AssertUtil.notEmpty(conflictList, "Conflict Column");
			sql.append(SqlConst.INSERT_INTO_CONFLICT_UPDATE_BEFORE);
			SqlConst.join(sql, conflictList, SqlConst.COMMA);
			sql.append(SqlConst.INSERT_INTO_CONFLICT_UPDATE_AFTER);
		}
	}

	@Override
	public Object[] toParameters() {
		var capacity = insertSqlSnippet.paramList.size() + updateSqlSnippet.paramList.size();
		List<Object> list = new ArrayList<>(capacity);
		list.addAll(insertSqlSnippet.paramList);
		list.addAll(updateSqlSnippet.paramList);
		return list.toArray();
	}
}
