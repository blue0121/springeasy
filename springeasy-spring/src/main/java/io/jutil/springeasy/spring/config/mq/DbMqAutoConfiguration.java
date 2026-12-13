package io.jutil.springeasy.spring.config.mq;

import io.jutil.springeasy.core.util.jdbc.DatabaseInfo;
import io.jutil.springeasy.core.util.jdbc.DatabaseUtil;
import io.jutil.springeasy.core.util.jdbc.JdbcDataType;
import io.jutil.springeasy.spring.config.SpringBeans;
import io.jutil.springeasy.spring.mq.DbConsumer;
import io.jutil.springeasy.spring.mq.DbProducer;
import io.jutil.springeasy.spring.mq.SpringConsumerListener;
import io.jutil.springeasy.spring.mq.dao.DeadLetterDao;
import io.jutil.springeasy.spring.mq.dao.MessageDao;
import io.jutil.springeasy.spring.mq.dao.SubscriptionDao;
import io.jutil.springeasy.spring.mq.service.MessageService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.BeanFactory;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.jdbc.core.JdbcTemplate;

import javax.sql.DataSource;
import java.util.List;
import java.util.concurrent.ExecutorService;

/**
 * @author Jin Zheng
 * @since 2026-09-02
 */
@Slf4j
@Configuration
@EnableConfigurationProperties(DbMqProperties.class)
@ConditionalOnProperty(prefix = "springeasy.mq", name = "enabled", havingValue = "true")
@SuppressWarnings("java:S6813")
public class DbMqAutoConfiguration {

	@Bean("io.jutil.springeasy.core.util.jdbc.DatabaseInfo")
	public DatabaseInfo databaseInfo(DataSource dataSource) {
		return DatabaseUtil.getDatabaseInfo(dataSource);
	}

	@Bean("io.jutil.springeasy.core.util.jdbc.JdbcDataType")
	public JdbcDataType jdbcDataType(DatabaseInfo databaseInfo) {
		return new JdbcDataType(databaseInfo.product());
	}

	@Bean("io.jutil.springeasy.spring.mq.dao.MessageDao")
	public MessageDao messageDao(JdbcTemplate jdbcTemplate, DatabaseInfo databaseInfo,
	                             JdbcDataType jdbcDataType) {
		return new MessageDao(jdbcTemplate, databaseInfo, jdbcDataType);
	}

	@Bean("io.jutil.springeasy.spring.mq.dao.SubscriptionDao")
	public SubscriptionDao subscriptionDao(JdbcTemplate jdbcTemplate, DatabaseInfo databaseInfo,
	                                       JdbcDataType jdbcDataType) {
		return new SubscriptionDao(jdbcTemplate, databaseInfo, jdbcDataType);
	}

	@Bean("io.jutil.springeasy.spring.mq.dao.DeadLetterDao")
	public DeadLetterDao deadLetterDao(JdbcTemplate jdbcTemplate, DatabaseInfo databaseInfo,
	                                   JdbcDataType jdbcDataType) {
		return new DeadLetterDao(jdbcTemplate, databaseInfo, jdbcDataType);
	}

	@Bean("io.jutil.springeasy.spring.mq.service.MessageService")
	public MessageService messageService(MessageDao messageDao, SubscriptionDao subscriptionDao,
	                                     DeadLetterDao deadLetterDao) {
		return new MessageService(messageDao, subscriptionDao, deadLetterDao);
	}

	@Bean("io.jutil.springeasy.spring.mq.DbProducer")
	public DbProducer dbProducer(MessageDao messageDao) {
		return new DbProducer(messageDao);
	}

	@Bean("io.jutil.springeasy.spring.mq.DbConsumer")
	public DbConsumer dbConsumer(DbMqProperties prop, BeanFactory beanFactory,
	                             MessageService messageService,
	                             List<SpringConsumerListener> listeners) {
		prop.check();
		if (prop.getConsumerMap().isEmpty()) {
			return null;
		}
		var consumer = new DbConsumer(prop, messageService);
		for (var entry : prop.getConsumerMap().entrySet()) {
			var config = entry.getValue();
			var listener = SpringBeans.getBean(listeners, config.getId());
			ExecutorService executor = null;
			if (config.isMultiThread()) {
				executor = beanFactory.getBean(config.getExecutor(), ExecutorService.class);
			}
			consumer.subscribe(entry.getKey(), listener, executor);
		}
		return consumer;
	}
}
