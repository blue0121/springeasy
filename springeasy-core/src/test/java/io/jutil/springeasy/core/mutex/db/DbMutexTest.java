package io.jutil.springeasy.core.mutex.db;

import io.jutil.springeasy.core.mutex.RenewScheduler;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Set;
import java.util.UUID;

/**
 * @author Jin Zheng
 * @since 2026-12-19
 */
@ExtendWith(MockitoExtension.class)
class DbMutexTest {
	@Mock
	SqlExecutor executor;
	@Mock
	RenewScheduler scheduler;

	DbMutex mutex;

	final String key = "key123";
	final String key2 = "key456";
	final String instanceId = UUID.randomUUID().toString();

	@BeforeEach
	void beforeEach() {
		mutex = new DbMutex();
		mutex.setSqlExecutor(executor);
		mutex.setRenewScheduler(scheduler);
		mutex.setInstanceId(instanceId);
		mutex.setJobId(key);
		mutex.setJobIdSet(Set.of(key2));
	}

	@Test
	void testGetter() {
		Assertions.assertNotNull(mutex.getKey());
	}

	@Test
	void testTryLock1() {
		Mockito.when(executor.canStart(Mockito.eq(key), Mockito.eq(instanceId), Mockito.any()))
				.thenReturn(true);
		Assertions.assertTrue(mutex.tryLock());
		Mockito.verify(scheduler).startRenew(Mockito.anyString());
	}

	@Test
	void testTryLock2() {
		Mockito.when(executor.canStart(Mockito.eq(key), Mockito.eq(instanceId), Mockito.any()))
				.thenReturn(false);
		Assertions.assertFalse(mutex.tryLock());
		Mockito.verify(scheduler, Mockito.never()).startRenew(Mockito.anyString());
	}

	@Test
	void testUnlock1() {
		mutex.unlock();
		Mockito.verify(executor, Mockito.never()).finish(Mockito.anyString());
		Mockito.verify(executor).delete(Mockito.anyString());
		Mockito.verify(scheduler).stopRenew(Mockito.anyString());
	}

	@Test
	void testUnlock2() {
		mutex.setJobId(key2);
		mutex.unlock();
		Mockito.verify(executor, Mockito.never()).delete(Mockito.anyString());
		Mockito.verify(executor).finish(Mockito.anyString());
		Mockito.verify(scheduler).stopRenew(Mockito.anyString());
	}
}
