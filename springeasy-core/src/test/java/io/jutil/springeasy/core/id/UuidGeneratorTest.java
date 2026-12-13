package io.jutil.springeasy.core.id;

import java.util.UUID;

/**
 * @author Jin Zheng
 * @since 2022-08-17
 */
class UuidGeneratorTest extends IdGeneratorTest<UUID> {
	UuidGeneratorTest() {
        generator = new UuidGenerator();
	}

    @Override
    protected String toString(UUID id) {
        return id.toString();
    }

}
