package io.jutil.springeasy.redis.id;

import io.jutil.springeasy.core.id.CyclicCounter;
import io.jutil.springeasy.spring.config.counter.CounterProperties;
import org.springframework.beans.BeansException;
import org.springframework.beans.factory.config.RuntimeBeanReference;
import org.springframework.beans.factory.support.BeanDefinitionRegistry;
import org.springframework.beans.factory.support.BeanDefinitionRegistryPostProcessor;
import org.springframework.beans.factory.support.RootBeanDefinition;
import org.springframework.boot.context.properties.bind.Binder;
import org.springframework.context.EnvironmentAware;
import org.springframework.core.env.Environment;

/**
 * @author Jin Zheng
 * @since 2025-07-16
 */
public class RedisCounterRegistry implements BeanDefinitionRegistryPostProcessor, EnvironmentAware {
	private CounterProperties prop;

	private void registryRedisCounter(BeanDefinitionRegistry registry,
	                                  CounterProperties.Item config) {
		RootBeanDefinition definition = null;
		switch (config.getCounterType()) {
			case REDIS:
				definition = new RootBeanDefinition(RedisCyclicCounter.class);
				var option = new CyclicCounter.Option(config.getMin(), config.getMax(), config.getLength());
				var constructors = definition.getConstructorArgumentValues();
				constructors.addIndexedArgumentValue(0, config.getId());
				constructors.addIndexedArgumentValue(1, option);
				constructors.addIndexedArgumentValue(2, new RuntimeBeanReference("redisTemplate"));
				break;
		}

		if (definition != null) {
			registry.registerBeanDefinition(config.getId(), definition);
		}
	}

	@Override
	public void postProcessBeanDefinitionRegistry(BeanDefinitionRegistry registry) throws BeansException {
		if (prop.getConfigs() == null || prop.getConfigs().isEmpty()) {
			return;
		}

		for (var config : prop.getConfigs()) {
			if (!config.isEnabled()) {
				continue;
			}

			this.registryRedisCounter(registry, config);
		}
	}

	@Override
	public void setEnvironment(Environment environment) {
		var result = Binder.get(environment).bind("springeasy.counter", CounterProperties.class);
		this.prop = result.get();
		this.prop.check();
	}
}
