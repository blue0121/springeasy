package io.jutil.springeasy.redis.mutex;

import io.jutil.springeasy.core.mutex.RenewScheduler;
import io.jutil.springeasy.core.util.WaitUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.script.RedisScript;
import org.springframework.data.redis.core.types.Expiration;

import java.util.List;
import java.util.concurrent.TimeUnit;
import java.util.function.Supplier;

/**
 * @author Jin Zheng
 * @since 2024-05-17
 */
@Slf4j
class RedisMutexImpl implements RedisMutex {
	private final StringRedisTemplate redisTemplate;
	private final String key;
	private final RenewScheduler renewScheduler;
	private final int keepAliveSec;
	private final int expireSec;
	private final String instanceId;
	private final RedisScript<Long> script;

	public RedisMutexImpl(StringRedisTemplate redisTemplate, String key,
	                      RenewScheduler renewScheduler) {
		this.redisTemplate = redisTemplate;
		this.key = key;
		this.renewScheduler = renewScheduler;
		this.keepAliveSec = renewScheduler.getKeepAliveSec();
		this.expireSec = renewScheduler.getExpireSec();
		this.instanceId = renewScheduler.getInstanceId();
		this.script = RedisScript.of("""
				if redis.call('get', KEYS[1]) == ARGV[1] then
				   return redis.call('del', KEYS[1])
				else
				   return 0
				end""", Long.class);
	}

	@Override
	public void lock() {
		long waitMillis = expireSec * 1000L;
		long start = System.currentTimeMillis();
		while (System.currentTimeMillis() - start < waitMillis) {
			if (!this.tryLock()) {
				return;
			}
			WaitUtil.sleep(keepAliveSec, TimeUnit.SECONDS);
		}
	}

	@Override
	public <T> T execute(Supplier<T> f) {
		T result = null;
		try {
			this.lock();
			log.info("Redis mutex lock, key: {}", key);
			result = f.get();
		} finally {
			this.unlock();
		}
		return result;
	}

	@Override
	public boolean tryLock() {
		var expiration = Expiration.seconds(expireSec);
		var success = redisTemplate.boundValueOps(key).setIfAbsent(instanceId, expiration);
		if (!Boolean.TRUE.equals(success)) {
			return false;
		}
		renewScheduler.startRenew(key);
		log.debug("RedisMutex lock, key: {}", key);
		return true;
	}

	@Override
	public void unlock() {
		redisTemplate.execute(script, List.of(key), instanceId);
		log.debug("RedisMutex unlock, key: {}", key);
	}

	@Override
	public String getKey() {
		return this.key;
	}
}
