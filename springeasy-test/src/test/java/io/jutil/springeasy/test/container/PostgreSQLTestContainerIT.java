package io.jutil.springeasy.test.container;

import io.jutil.springeasy.test.BaseTest;
import io.jutil.springeasy.test.util.DateUtil;
import lombok.extern.slf4j.Slf4j;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;

import java.time.LocalDateTime;

/**
 * @author Jin Zheng
 * @since 2025-07-12
 */
@Slf4j
class PostgreSQLTestContainerIT implements PostgreSQLTest, BaseTest {
	@Autowired
	JdbcTemplate jdbcTemplate;

	@BeforeEach
	void beforeEach() {
		jdbcTemplate.update("TRUNCATE TABLE uc_user");
		var timeZone = jdbcTemplate.queryForObject("SHOW TIME ZONE", String.class);
		var now1 = jdbcTemplate.queryForObject("SELECT NOW()", LocalDateTime.class);
		var now2 = jdbcTemplate.queryForObject("SELECT CURRENT_TIMESTAMP", LocalDateTime.class);
		log.info("time zone: {}, now: {}, current_timestamp: {}", timeZone, now1, now2);
	}

	@Test
	void test() {
		var id = 1;
		var name = "blue";
		var now = DateUtil.now();
		var insertSql = "INSERT INTO uc_user (id, name, create_time) VALUES (?, ?, ?)";
		jdbcTemplate.update(insertSql, id, name, now);

		var selectSql = "SELECT * FROM uc_user WHERE id = ?";
		var view = jdbcTemplate.queryForObject(selectSql, UserEntity.ROW_MAPPER, id);
		Assertions.assertEquals(id, view.getId());
		Assertions.assertEquals(name, view.getName());
		log.info("currentTime, java: {}, postgresql: {}", now, view.getCreateTime());
		Assertions.assertTrue(DateUtil.equal(now, view.getCreateTime()));
	}

}
