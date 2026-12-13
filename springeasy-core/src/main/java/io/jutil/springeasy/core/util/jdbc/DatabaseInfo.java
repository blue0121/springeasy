package io.jutil.springeasy.core.util.jdbc;

/**
 * @author Jin Zheng
 * @since 2026-04-11
 */
public record DatabaseInfo(DatabaseProduct product, String databaseVersion,
                           String driverName, String driverVersion) {
}
