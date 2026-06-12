package com.lmlasmo.gioscito.scheme.property.defaultoption.impl;

import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.OffsetDateTime;
import java.util.function.Supplier;
import java.util.function.UnaryOperator;

import com.lmlasmo.gioscito.core.scheme.model.FieldScheme;
import com.lmlasmo.gioscito.core.scheme.model.FieldType;
import com.lmlasmo.gioscito.scheme.property.defaultoption.DefaultPropertyOption;
import com.lmlasmo.gioscito.scheme.type.DateTimeType;
import com.lmlasmo.gioscito.scheme.type.DateTimeType.DateTimeMode;
import com.lmlasmo.gioscito.scheme.type.DateType;
import com.lmlasmo.gioscito.scheme.type.TimeType;

import lombok.Getter;

@Getter
public class NowOption implements DefaultPropertyOption {

	private final String name = NowOptionParser.NAME;

	@Override
	public UnaryOperator<Object> resolveDefault(FieldScheme field) {
		Supplier<Object> defaultValue = extractDefaultValue(field.getType());

		return value -> {
			if (value != null) return value;

			return defaultValue.get();
		};
	}

	private Supplier<Object> extractDefaultValue(FieldType type) {
		if(type instanceof DateType) {
			return () -> LocalDate.now();
		}else if(type instanceof TimeType) {
			return () -> LocalTime.now();
		}else if(type instanceof DateTimeType dttype) {
			return extractDefaultValue(dttype.getMode());
		}

		return null;
	}
	
	private Supplier<Object> extractDefaultValue(DateTimeMode mode) {
		return switch (mode) {
			case LOCAL: {
				yield () -> LocalDateTime.now();
			}
			case OFFSET: {
				yield () -> OffsetDateTime.now();
			}
			case TIMESTAMP: {
				yield () -> Instant.now();
			}
		};
	}
	
	
	public static NowOptionParser optionParser() {
		return new NowOptionParser();
	}
	
	public static NowOptionValidator optionValidator() {
		return new NowOptionValidator();
	}
	
}