package io.jutil.springeasy.core.util.jdbc;

/**
 * @author Jin Zheng
 * @since 2026-04-07
 */
public interface SqlSnippet {

	boolean isValid();

	String toSql();

	Object[] toParameters();

}
