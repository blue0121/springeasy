package io.jutil.springeasy.redis.id;


import io.jutil.springeasy.core.id.AbstractCyclicCounter;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.core.script.DefaultRedisScript;

import java.util.List;

/**
 * @author Jin Zheng
 * @since 2025-07-16
 */
public class RedisCyclicCounter extends AbstractCyclicCounter {
	private static final String PREFIX = "__redis_counter__:";
	private final RedisTemplate<String, Object> redisTemplate;

	private final String script = """
			local current = redis.call('GET', KEYS[1])
			local min = tonumber(ARGV[1])
			local max = tonumber(ARGV[2])
			
			if current == false or tonumber(current) == nil then
			    redis.call('SET', KEYS[1], min)
			    return min
			else
			    local value = tonumber(current)
			    local next = value + 1
			    if next > max then
			        next = min
			    end
			    redis.call('SET', KEYS[1], next)
			    return next
			end""";

	public RedisCyclicCounter(String id, Option option, RedisTemplate<String, Object> redisTemplate) {
		super(id, option);
		this.redisTemplate = redisTemplate;
	}

	@Override
	protected long nextId(String key) {
		var option = this.getOption(key);
		var redisKey = this.getRedisKey(key);
		var redisScript = new DefaultRedisScript<>(script, Long.class);
		return redisTemplate.execute(redisScript, List.of(redisKey), option.min(), option.max());
	}

	@Override
	public Type getType() {
		return Type.REDIS;
	}

	private String getRedisKey(String key) {
		return PREFIX + id + ":" + key;
	}
}
