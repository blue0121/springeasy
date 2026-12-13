package io.jutil.springeasy.core.convert;

import org.springframework.core.convert.converter.Converter;
import org.springframework.core.convert.converter.ConverterFactory;

import java.time.temporal.TemporalAccessor;
import java.util.Date;

/**
 * @author Jin Zheng
 * @since 2023-06-02
 */
public class LocalDateToDateConverterFactory implements ConverterFactory<TemporalAccessor, Date> {

	@Override
	public <T extends Date> Converter<TemporalAccessor, T> getConverter(Class<T> targetType) {
		if (DateTimeConst.DATE_SET.contains(targetType)) {
			return new LocalDateToDate<>(targetType);
		}
		return null;
	}

	private class LocalDateToDate<T extends Date> implements Converter<TemporalAccessor, T> {
		private final Class<T> clazz;

		public LocalDateToDate(Class<T> clazz) {
			this.clazz = clazz;
		}

		@Override
		@SuppressWarnings("unchecked")
		public T convert(TemporalAccessor source) {
			var date = this.toDate(source);
			return DateTimeConst.toDate(date, clazz);
		}

		private Date toDate(TemporalAccessor source) {
			return TemporalAccessorUtil.toDate(source);
		}
	}
}
