package io.jutil.springeasy.core.util;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Set;

/**
 * @author Jin Zheng
 * @since 2026-09-26
 */
class MapUtilTest {

	@Test
	void testToMap() {
		var u1 = new User(1, 100, "name1");
		var u2 = new User(2, 101, "name2");
		var map = MapUtil.toMap(List.of(u1, u2), User::id);
		Assertions.assertEquals(2, map.size());
		Assertions.assertEquals(u1, map.get(1));
		Assertions.assertEquals(u2, map.get(2));
	}

	@Test
	void testToMapList() {
		var u1 = new User(1, 100, "name1");
		var u2 = new User(2, 100, "name2");
		var u3 = new User(3, 101, "name3");
		var map = MapUtil.toMapList(List.of(u1, u2, u3), User::typeId);
		Assertions.assertEquals(2, map.size());
		Assertions.assertEquals(List.of(u1, u2), map.get(100));
		Assertions.assertEquals(List.of(u3), map.get(101));
	}

	@Test
	void testToMapSet() {
		var u1 = new User(1, 100, "name1");
		var u2 = new User(2, 100, "name2");
		var u3 = new User(3, 101, "name3");
		var map = MapUtil.toMapSet(List.of(u1, u2, u3), User::typeId);
		Assertions.assertEquals(2, map.size());
		Assertions.assertEquals(Set.of(u1, u2), map.get(100));
		Assertions.assertEquals(Set.of(u3), map.get(101));
	}


	public record User (int id, int typeId, String name) {}
}
