package io.jutil.springeasy.test.container;

import lombok.extern.slf4j.Slf4j;
import org.testcontainers.containers.output.Slf4jLogConsumer;
import org.testcontainers.mysql.MySQLContainer;

import java.util.HashMap;
import java.util.Map;

/**
 * @author Jin Zheng
 * @since 2025-06-10
 */
@Slf4j
public class MySQLTestContainer extends MySQLContainer {
	private static final String DOCKER_IMAGE = "mysql:26.10";

	public static final MySQLTestContainer CONTAINER = (MySQLTestContainer) new MySQLTestContainer()
			.withDatabaseName("test_db")
			.withUsername("test_username")
			.withPassword("test_password")
			.withEnv("TZ", "Asia/Shanghai")
			.withCommand("--default-time-zone=Asia/Shanghai")
			.withUrlParam("serverTimezone", "Asia/Shanghai")
			.withReuse(true)
			.withLogConsumer(new Slf4jLogConsumer(log));

	static {
		CONTAINER.start();
		Runtime.getRuntime().addShutdownHook(new Thread(CONTAINER::destroy));
	}

	private MySQLTestContainer() {
		super(DOCKER_IMAGE);
	}

	public void destroy() {
		super.stop();
	}

	@Override
	@SuppressWarnings("java:S1186")
	public void stop() {
	}

	public static Map<String, String> getProperties() {
		Map<String, String> map = new HashMap<>();
		map.put("spring.datasource.driver-class-name", CONTAINER.getDriverClassName());
		map.put("spring.datasource.url", CONTAINER.getJdbcUrl());
		map.put("spring.datasource.username", CONTAINER.getUsername());
		map.put("spring.datasource.password", CONTAINER.getPassword());
		log.info(">>>>>>>>> MySQL Jdbc Url: {}", CONTAINER.getJdbcUrl());
		return map;
	}
}
