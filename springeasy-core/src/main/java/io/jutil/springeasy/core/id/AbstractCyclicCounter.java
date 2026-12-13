package io.jutil.springeasy.core.id;

import io.jutil.springeasy.core.util.AssertUtil;
import io.jutil.springeasy.core.util.StringUtil;
import io.jutil.springeasy.core.validation.ValidationUtil;
import lombok.extern.slf4j.Slf4j;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * @author Jin Zheng
 * @since 2025-07-16
 */
@Slf4j
public abstract class AbstractCyclicCounter implements CyclicCounter {
	protected static final String KEY_DEFAULT = "__default__";
	private final Map<String, Option> optionMap = new ConcurrentHashMap<>();
	protected final String id;

	protected AbstractCyclicCounter(String id, Option option) {
		AssertUtil.notEmpty(id, "id");
		ValidationUtil.valid(option);
		optionMap.put(KEY_DEFAULT, option);
		this.id = id;
	}

	@Override
	public String next(String key) {
		AssertUtil.notEmpty(key, "Key");
		var option = this.getOption(key);
		var id = this.nextId(key);
		var strId = String.valueOf(id);
		return StringUtil.leftPad(strId, option.length(), "0");
	}

	protected abstract long nextId(String key);

	@Override
	public void putOption(String key, Option option) {
		AssertUtil.notEmpty(key, "Key");
		ValidationUtil.valid(option);
		optionMap.put(key, option);
	}

	@Override
	public Option getOption(String key) {
		var option = optionMap.get(key);
		if (option == null) {
			option = optionMap.get(KEY_DEFAULT);
		}
		return option;
	}

	@Override
	public String getId() {
		return id;
	}
}
