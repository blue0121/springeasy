package io.jutil.springeasy.core.util;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Function;

/**
 * @author Jin Zheng
 * @since 2025-10-17
 */
public class ListUtil {
	private ListUtil() {}

	@SafeVarargs
	public static <T> List<T> mergeList(List<T>... lists) {
		if (lists == null) {
			return List.of();
		}
		var count = count(lists);
		List<T> mergedList = new ArrayList<>(count);
		for (var list : lists) {
			if (list == null || list.isEmpty()) {
				continue;
			}
			mergedList.addAll(list);
		}
		return mergedList;
	}

	public static int count(List<?> ... lists) {
		int count = 0;
		if (lists == null) {
			return count;
		}
		for (var list : lists) {
			if (list == null || list.isEmpty()) {
				continue;
			}
			count += list.size();
		}
		return count;
	}

	public static <T, R> List<R> convertTo(List<T> list, Function<T, R> convertFunc) {
		List<R> result = new ArrayList<>();
		if (list == null || list.isEmpty()) {
			return result;
		}
		AssertUtil.notNull(convertFunc, "convert function");
		for (T t : list) {
			result.add(convertFunc.apply(t));
		}
		return result;
	}
}
