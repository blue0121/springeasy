package io.jutil.springeasy.core.id;

import io.jutil.springeasy.core.cache.Singleton;

import java.util.UUID;

/**
 * @author Jin Zheng
 * @since 2023-10-28
 */
public class IdGeneratorFactory {

	private IdGeneratorFactory() {
	}

	public static Long longId() {
		return longId(0);
	}

	public static Long longId(int machineId) {
		var param = LongEpochIdGenerator.class.getName() + machineId;
		var id = Singleton.get(param, k -> {
			var options = new EpochOptions(machineId);
			return new LongEpochIdGenerator(options);
		});
		return id.generate();
	}

	public static UUID uuid() {
		var id = Singleton.get(UuidGenerator.class, k -> new UuidGenerator());
		return id.generate();
	}

	public static UUID uuid(long nodeId) {
		var param = UuidGenerator.class.getName() + nodeId;
		var id = Singleton.get(param, k -> new UuidGenerator(nodeId));
		return id.generate();
	}
}
