package io.jutil.springeasy.spring.scheduler;

import io.jutil.springeasy.core.mutex.MutexFactory;
import io.jutil.springeasy.core.scheduler.CronScheduleJob;
import io.jutil.springeasy.spring.config.SpringBeans;
import io.jutil.springeasy.spring.config.schedule.ScheduleProperties;
import org.jspecify.annotations.Nullable;
import org.springframework.beans.BeansException;
import org.springframework.beans.factory.BeanFactory;
import org.springframework.beans.factory.BeanFactoryAware;
import org.springframework.beans.factory.FactoryBean;
import org.springframework.beans.factory.InitializingBean;

import java.util.List;
import java.util.concurrent.ExecutorService;

/**
 * @author Jin Zheng
 * @since 2024-03-01
 */
public class CronScheduleJobFactoryBean implements FactoryBean<CronScheduleJob>,
		BeanFactoryAware, InitializingBean {
	private final ScheduleProperties prop;
	private final MutexFactory mutexFactory;
	private final List<SpringSchedulerJob> jobList;
	private BeanFactory beanFactory;
	private CronScheduleJob cronScheduleJob;

	public CronScheduleJobFactoryBean(ScheduleProperties prop, MutexFactory mutexFactory,
	                                  List<SpringSchedulerJob> jobList) {
		this.prop = prop;
		this.mutexFactory = mutexFactory;
		this.jobList = jobList;
	}

	@Override
	public @Nullable CronScheduleJob getObject() {
		return cronScheduleJob;
	}

	@Override
	public @Nullable Class<?> getObjectType() {
		return CronScheduleJob.class;
	}

	@Override
	public void setBeanFactory(BeanFactory beanFactory) throws BeansException {
		this.beanFactory = beanFactory;
	}

	@Override
	public void afterPropertiesSet() {
		var executor = beanFactory.getBean(prop.getExecutor(), ExecutorService.class);
		cronScheduleJob = new CronScheduleJob(executor, mutexFactory);
		for (var config : prop.getConfigs()) {
			if (!config.isEnabled()) {
				continue;
			}

			ExecutorService localExecutor = null;
			if (config.getExecutor() != null && !config.getExecutor().isEmpty()) {
				localExecutor = beanFactory.getBean(config.getExecutor(), ExecutorService.class);
			}
			var job = SpringBeans.getBean(jobList, config.getId());
			cronScheduleJob.add(config.getId(), config.getCronTrigger(), job, localExecutor);
		}
	}
}
