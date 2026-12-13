package io.jutil.springeasy.spring.config.counter;

import io.jutil.springeasy.core.id.CyclicCounter;
import io.jutil.springeasy.core.util.AssertUtil;
import io.jutil.springeasy.spring.config.PropertiesChecker;
import io.jutil.springeasy.spring.config.PropertiesUtil;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;

import java.util.List;

/**
 * @author Jin Zheng
 * @since 2025-07-16
 */
@Getter
@Setter
@NoArgsConstructor
@ConfigurationProperties("springeassy.counter")
public class CounterProperties implements PropertiesChecker {
    private boolean enabled;
    private List<Item> configs;

    @Override
    public void check() {
        if (!enabled) {
            return;
        }
        PropertiesUtil.check(configs);
    }


    @Getter
    @Setter
    @NoArgsConstructor
    public static class Item implements PropertiesChecker {
        private String id;
        private boolean enabled = true;
        private String type;
        private int min;
        private int max;
        private int length;

        private CyclicCounter.Type counterType;

        @Override
        public void check() {
            if (!enabled) {
                return;
            }
            AssertUtil.notEmpty(type, "Type");
            AssertUtil.positive(min, "Min");
            AssertUtil.positive(max, "Max");
            AssertUtil.positive(length, "Length");
            this.counterType = CyclicCounter.Type.getType(type);
            AssertUtil.notNull(counterType, "CounterType");
        }
    }

}
