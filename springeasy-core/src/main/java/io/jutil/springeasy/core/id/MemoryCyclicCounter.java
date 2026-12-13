package io.jutil.springeasy.core.id;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * @author Jin Zheng
 * @since 2025-07-16
 */
public class MemoryCyclicCounter extends AbstractCyclicCounter {
	private final Map<String, AtomicInteger> counterMap = new ConcurrentHashMap<>();

	public MemoryCyclicCounter(String id, Option option) {
		super(id, option);
		counterMap.put(KEY_DEFAULT, this.newCounter());
	}

	@Override
	protected long nextId(String key) {
		var counter = counterMap.computeIfAbsent(key, k -> new AtomicInteger());
		var option = this.getOption(key);
		while (true) {
			int current = counter.get();
			int next = (current >= option.max()) ? option.min() : current + 1;
			if (counter.compareAndSet(current, next)) {
				return next;
			}
		}
	}

	private AtomicInteger newCounter() {
		return new AtomicInteger();
	}

	@Override
	public Type getType() {
		return Type.MEMORY;
	}
}
