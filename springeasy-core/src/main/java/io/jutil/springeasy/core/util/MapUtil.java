package io.jutil.springeasy.core.util;

import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Function;

/**
 * @author Jin Zheng
 * @since 2026-09-26
 */
public class MapUtil {
	private MapUtil() {
	}

	public static <K, V> Map<K, V> toMap(Collection<V> objectList, Function<V, K> keyFunction) {
		Map<K, V> map = new HashMap<>();
		if (objectList == null || objectList.isEmpty()) {
			return map;
		}
		AssertUtil.notNull(keyFunction, "key function");
		for (V object : objectList) {
			var key = keyFunction.apply(object);
			map.put(key, object);
		}
		return map;
	}

	public static <K, V> Map<K, List<V>> toMapList(Collection<V> objectList,
	                                               Function<V, K> keyFunction) {
		Map<K, List<V>> map = new HashMap<>();
		if (objectList == null || objectList.isEmpty()) {
			return map;
		}
		AssertUtil.notNull(keyFunction, "key function");
		for (V object : objectList) {
			var key = keyFunction.apply(object);
			map.computeIfAbsent(key, k -> new ArrayList<>()).add(object);
		}
		return map;
	}

	public static <K, V> Map<K, Set<V>> toMapSet(Collection<V> objectList,
	                                             Function<V, K> keyFunction) {
		Map<K, Set<V>> map = new HashMap<>();
		if (objectList == null || objectList.isEmpty()) {
			return map;
		}
		AssertUtil.notNull(keyFunction, "key function");
		for (V object : objectList) {
			var key = keyFunction.apply(object);
			map.computeIfAbsent(key, k -> new HashSet<>()).add(object);
		}
		return map;
	}
}
