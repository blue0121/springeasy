package io.jutil.springeasy.spring.config.mq;

import io.jutil.springeasy.core.mq.ConsumerTopic;
import io.jutil.springeasy.core.util.AssertUtil;
import io.jutil.springeasy.spring.config.PropertiesChecker;
import io.jutil.springeasy.spring.config.PropertiesUtil;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * @author Jin Zheng
 * @since 2026-09-02
 */
@Getter
@Setter
@NoArgsConstructor
@ConfigurationProperties("springeasy.mq")
public class DbMqProperties implements PropertiesChecker {
	private boolean enabled;
	private String type;
	private int keepAliveSec;
	private int pullDurationSec;
	private int pullSize;
	private int maxRetryTimes;
	private int retryIntervalSec;
	private int purgeDay;
	private List<ConsumerProperties> consumers;

	private final Map<ConsumerTopic, ConsumerProperties> consumerMap = new HashMap<>();

	@Override
	public void check() {
		if (!enabled) {
			return;
		}

		AssertUtil.notNull(type, "type");
		AssertUtil.nonNegative(keepAliveSec, "keep-alive-sec");
		AssertUtil.nonNegative(pullDurationSec, "pull-duration-sec");
		AssertUtil.nonNegative(pullSize, "pull-size");
		AssertUtil.nonNegative(maxRetryTimes, "max-retry-times");
		AssertUtil.nonNegative(retryIntervalSec, "retry-interval-sec");
		AssertUtil.nonNegative(purgeDay, "purge-day");
		PropertiesUtil.check(consumers, c -> {
			if (!c.isEnabled()) {
				return;
			}
			var key = c.toKey();
			if (consumerMap.containsKey(key)) {
				throw new IllegalArgumentException("消费者配置重复: topic[" + c.topic + "], group[" + c.group + "]");
			}
			consumerMap.put(key, c);
		});
	}

	public int getExpireSec() {
		return this.keepAliveSec * 5;
	}

	@Getter
	@Setter
	@NoArgsConstructor
	public static class ConsumerProperties implements PropertiesChecker {
		private boolean enabled = true;
		private String id;
		private String group;
		private String topic;
		private String executor;

		public boolean isMultiThread() {
			return executor != null && !executor.isBlank();
		}

		public ConsumerTopic toKey() {
			return ConsumerTopic.create(topic, group);
		}

		@Override
		public void check() {
			if (!enabled) {
				return;
			}
			AssertUtil.notEmpty(id, "id");
			AssertUtil.notEmpty(topic, "topic");
			AssertUtil.notEmpty(group, "group");
		}
	}

}
