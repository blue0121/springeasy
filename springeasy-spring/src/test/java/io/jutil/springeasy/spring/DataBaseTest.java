package io.jutil.springeasy.spring;

import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.test.context.SpringBootTest;

/**
 * @author Jin Zheng
 * @since 2026-05-11
 */
@SpringBootTest(classes = DataBaseTest.Application.class)
public interface DataBaseTest {

	@SpringBootApplication
	class Application {
	}
}
