package io.jutil.springeasy.core.scheduler;

/**
 * @author Jin Zheng
 * @since 2024-03-04
 */
public interface ResourceEntity {

	String getJobId();

	String getResourceId();

	String getMutexKey();
}
