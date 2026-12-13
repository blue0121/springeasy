package io.jutil.springeasy.core.util.jdbc;

/**
 * @author Jin Zheng
 * @since 2026-04-08
 */
public class DeleteSql extends WhereSqlSnippet {
	private final String table;

	public DeleteSql(String table) {
		this.table = table;
	}

	@Override
	public String toSql() {
		var sql = new StringBuilder(SqlConst.INIT_SQL_LENGTH);
		sql.append(SqlConst.DELETE_FROM).append(table);
		this.toSql(sql);
		return sql.toString();
	}
}
