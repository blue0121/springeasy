package io.jutil.springeasy.core.util.jdbc;

import io.jutil.springeasy.core.collection.Sort;
import io.jutil.springeasy.core.util.AssertUtil;

import java.util.Map;

/**
 * @author Jin Zheng
 * @since 2026-04-06
 */
public class QuerySql extends WhereSqlSnippet {
	private final StringBuilder sql = new StringBuilder(SqlConst.INIT_SQL_LENGTH);
	private final Map<String, String> fieldMap;
	private Sort sort;
	private int limit = -1;
	private int offset = -1;

	public QuerySql(Map<String, String> fieldMap) {
		AssertUtil.notEmpty(fieldMap, "sortFieldMap");
		this.fieldMap = fieldMap;
	}

	public void add(String snippet) {
		sql.append(snippet);
	}

	public void setSort(Sort sort) {
		this.sort = sort;
	}

	public void setLimit(int limit) {
		this.setLimit(limit, 0);
	}

	public void setLimit(int limit, int offset) {
		this.limit = limit;
		this.offset = offset;
	}

	@Override
	public boolean isValid() {
		return true;
	}

	@Override
	public String toSql() {
		super.toSql(sql);
		if (sort != null) {
			sql.append(SqlConst.ORDER_BY);
			sql.append(sort.toOrderByString(fieldMap));
		}
		if (limit > 0) {
			sql.append(SqlConst.LIMIT).append(limit);
		}
		if (offset > -1) {
			sql.append(SqlConst.OFFSET).append(offset);
		}
		return sql.toString();
	}
}
