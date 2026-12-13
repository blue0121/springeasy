package io.jutil.springeasy.core.util;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

import java.util.List;

/**
 * @author Jin Zheng
 * @since 2025-09-28
 */
class ListUtilTest {

	@Test
	void testMergeList() {
		List<Integer> list1 = List.of(1);
		List<Integer> list2 = List.of(2);
		List<Integer> list3 = List.of(3);
		Assertions.assertEquals(3, ListUtil.count(list1, list2, list3));
		List<Integer> list = ListUtil.mergeList(list1, list2, list3);
		Assertions.assertEquals(3, list.size());
		Assertions.assertEquals(List.of(1, 2, 3), list);
	}

	@Test
	void testMergeList2() {
		Assertions.assertEquals(0, ListUtil.count(null));
		Assertions.assertEquals(0, ListUtil.count());
		Assertions.assertTrue(ListUtil.mergeList(null).isEmpty());
		Assertions.assertTrue(ListUtil.mergeList().isEmpty());
	}

	@Test
	void testMergeList3() {
		List<Integer> list1 = List.of(1);
		Assertions.assertEquals(1, ListUtil.count(list1, null));
		List<Integer> list = ListUtil.mergeList(list1, null);
		Assertions.assertEquals(1, list.size());
		Assertions.assertEquals(List.of(1), list);
	}

	@Test
	void testConvertTo() {
		var list = List.of(1, 2, 3);
		var result = ListUtil.convertTo(list, e -> e * 10);
		Assertions.assertEquals(List.of(10, 20, 30), result);
	}
}
