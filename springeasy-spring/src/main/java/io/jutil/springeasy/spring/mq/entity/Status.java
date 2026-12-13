package io.jutil.springeasy.spring.mq.entity;

import io.jutil.springeasy.core.codec.json.Dict;
import lombok.Getter;

/**
 * @author Jin Zheng
 * @since 2026-08-09
 */
@Getter
public enum Status implements Dict {
	READY(0, "READY"),
	INFLIGHT(1, "INFLIGHT"),
	SUCCEED(2, "SUCCEED"),
	FAILED(3, "FAILED");

	;

	private final int code;
	private final String label;

	Status(int code, String label) {
		this.code = code;
		this.label = label;
	}
}
