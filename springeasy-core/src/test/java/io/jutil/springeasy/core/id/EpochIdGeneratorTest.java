package io.jutil.springeasy.core.id;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.time.ZoneOffset;

/**
 * @author Jin Zheng
 * @since 2022-08-12
 */
class EpochIdGeneratorTest {

    @Test
    void testEpoch() {
        var now1 = LocalDateTime.now(ZoneOffset.UTC);
        var now2 = System.currentTimeMillis();
        var ts1 = now1.atZone(ZoneOffset.UTC).toInstant().toEpochMilli();
        System.out.println(ts1);
        System.out.println(now2);
        Assertions.assertTrue(Math.abs(now2 - ts1) < 100);
    }

}
