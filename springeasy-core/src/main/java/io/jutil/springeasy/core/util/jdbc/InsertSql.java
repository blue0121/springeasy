package io.jutil.springeasy.core.util.jdbc;

/**
 * @author Jin Zheng
 * @since 2026-04-08
 */
public class InsertSql implements SqlSnippet {
	private final String table;
	private final DatabaseProduct product;
	private final InsertSqlSnippet sqlSnippet;

	public InsertSql(String table) {
		this(table, null);
	}

	public InsertSql(String table, DatabaseProduct product) {
		this.table = table;
		this.product = product;
		this.sqlSnippet = new InsertSqlSnippet(product);
	}

	public void addExpressionValue(boolean condition, String column, String expression) {
		sqlSnippet.addExpressionValue(condition, column, expression);
	}

	public void addValue(String column, String param) {
		sqlSnippet.addValue(column, param);
	}

	public void addValue(boolean condition, String column, int param) {
		sqlSnippet.addValue(condition, column, param);
	}

	public void addValue(boolean condition, String column, long param) {
		sqlSnippet.addValue(condition, column, param);
	}

	public void addValue(String column, Object param) {
		sqlSnippet.addValue(column, param);
	}

	@Override
	public boolean isValid() {
		return sqlSnippet.isValid();
	}

	@Override
	public String toSql() {
		var sql = new StringBuilder(SqlConst.INIT_SQL_LENGTH);
		this.addInsertIgnore(sql);
		sqlSnippet.toSql(sql);
		this.addInsertConflict(sql);
		return sql.toString();
	}

	private void addInsertIgnore(StringBuilder sql) {
		var insertInto = SqlConst.INSERT_INTO;
		if (product != null && product == DatabaseProduct.MYSQL) {
			insertInto = SqlConst.INSERT_IGNORE_INTO;
		}
		sql.append(insertInto).append(table);
	}

	private void addInsertConflict(StringBuilder sql) {
		if (product != null && product == DatabaseProduct.POSTGRESQL) {
			sql.append(SqlConst.INSERT_INTO_CONFLICT);
		}
	}

	@Override
	public Object[] toParameters() {
		return sqlSnippet.paramList.toArray();
	}
}
