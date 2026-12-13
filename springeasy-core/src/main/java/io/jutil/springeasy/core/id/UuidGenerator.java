package io.jutil.springeasy.core.id;

import java.security.SecureRandom;
import java.util.UUID;

/**
 * @author Jin Zheng
 * @since 2026-12-13
 */
class UuidGenerator extends AbstractIdGenerator<UUID> {
	private static final SecureRandom RANDOM = new SecureRandom();
	private static final long NODE_ID_MASK = 0x3FFFFFFFFFFFFFFFL;

	private final long nodeId;

	UuidGenerator() {
		this(RANDOM.nextLong() & NODE_ID_MASK);
	}

	UuidGenerator(long nodeId) {
		super(12);
		if ((nodeId & ~NODE_ID_MASK) != 0) {
			throw new IllegalArgumentException("Invalid node ID");
		}
		this.nodeId = nodeId;
	}

	public synchronized UUID generate() {
		this.generateSequence();

		// 48-bit timestamp | 4-bit version | 12-bit counter
		long msb = (lastTimestamp << 16) | 0x7000L | sequence;

		// 2-bit variant | 62-bit node ID
		long lsb = 0x8000000000000000L | nodeId;

		return new UUID(msb, lsb);
	}

}
