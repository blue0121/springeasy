package io.jutil.springeasy.core.util.jdbc;

import org.jspecify.annotations.NonNull;

/**
 * @author Jin Zheng
 * @since 2026-04-11
 */
public enum DatabaseProduct {
	MYSQL,
	POSTGRESQL,
	H2,
	;

	public static @NonNull DatabaseProduct getProduct(String strProduct) {
		for (var product : DatabaseProduct.values()) {
			if (product.name().equalsIgnoreCase(strProduct)) {
				return product;
			}
		}
		throw new IllegalArgumentException("未知的数据库名称");
	}

	public boolean supportInsertConflict() {
		return this == DatabaseProduct.MYSQL || this == DatabaseProduct.POSTGRESQL;
	}
}
