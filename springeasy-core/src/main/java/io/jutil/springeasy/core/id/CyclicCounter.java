package io.jutil.springeasy.core.id;

import jakarta.validation.constraints.Min;

/**
 * @author Jin Zheng
 * @since 2025-07-16
 */
public interface CyclicCounter {

	String next(String key);

	void putOption(String key, Option option);

	Option getOption(String key);

	Type getType();

	String getId();

	record Option(
			@Min(value = 0, message = "最小值不能小于0") int min,
			@Min(value = 1, message = "最大值不能小于1") int max,
			@Min(value = 1, message = "长度不能小于1") int length
	) {}

	enum Type {
		MEMORY,
		REDIS,
		;

		public static Type getType(String key) {
			for (var type : values()) {
				if (type.name().equalsIgnoreCase(key)) {
					return type;
				}
			}
			return null;
		}
	}
}
