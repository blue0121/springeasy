package io.jutil.springeasy.core.convert;

import org.springframework.core.convert.converter.Converter;

import java.time.temporal.TemporalAccessor;
import java.util.Date;

/**
 * @author Jin Zheng
 * @since 2023-06-01
 */
public class LocalDateToDateConverter implements Converter<TemporalAccessor, Date> {

    @Override
    public Date convert(TemporalAccessor source) {
        var date = TemporalAccessorUtil.toDate(source);
        if (date == null) {
            throw new IllegalArgumentException("Unsupported type: " + source.getClass().getName());
        }
        return date;
    }
}
