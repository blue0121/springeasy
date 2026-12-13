package io.jutil.springeasy.redis.config;

import io.jutil.springeasy.redis.id.RedisCounterRegistry;
import io.jutil.springeasy.spring.config.counter.CounterProperties;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * @author Jin Zheng
 * @since 2023-10-05
 */
@Configuration(proxyBeanMethods = false)
@EnableConfigurationProperties(CounterProperties.class)
@ConditionalOnProperty(prefix = "springeasy.counter", name = "enabled", havingValue = "true")
public class RedisCounterAutoConfiguration {

	@Bean
	public static RedisCounterRegistry redisCounterRegistry() {
		return new RedisCounterRegistry();
	}
}
