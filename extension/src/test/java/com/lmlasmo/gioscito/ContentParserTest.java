package com.lmlasmo.gioscito;

import java.io.IOException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.OffsetDateTime;
import java.util.Date;
import java.util.UUID;

import org.junit.jupiter.api.Test;

import com.lmlasmo.gioscito.core.content.CollectionContentParserException;
import com.lmlasmo.gioscito.core.scheme.model.FieldScheme;
import com.lmlasmo.gioscito.core.scheme.model.FieldType;
import com.lmlasmo.gioscito.core.scheme.model.impl.ArrayType;
import com.lmlasmo.gioscito.scheme.type.BooleanType;
import com.lmlasmo.gioscito.scheme.type.DateTimeType;
import com.lmlasmo.gioscito.scheme.type.DateType;
import com.lmlasmo.gioscito.scheme.type.DecimalType;
import com.lmlasmo.gioscito.scheme.type.EmailType;
import com.lmlasmo.gioscito.scheme.type.EnumType;
import com.lmlasmo.gioscito.scheme.type.IntegerType;
import com.lmlasmo.gioscito.scheme.type.StringType;
import com.lmlasmo.gioscito.scheme.type.TimeType;
import com.lmlasmo.gioscito.scheme.type.URLType;
import com.lmlasmo.gioscito.scheme.type.UUIDType;
import com.lmlasmo.gioscito.tool.ContentProcessorTestTool;

class ContentParserTest {	

	@Test
	void loadStringTypeWithError() throws IOException {
		ContentProcessorTestTool.assertLoadable(
				"/scheme/type/test-string.yaml",
				StringType.class,
				CollectionContentParserException.class,
				field -> new Object()
				);
	}
	
	@Test
	void loadStringTypeWithoutError() throws IOException {
		ContentProcessorTestTool.assertLoadable(
				"/scheme/type/test-string.yaml",
				StringType.class,
				field -> "String"
				);
	}
	
	@Test
	void loadIntegerTypeWithError() throws IOException {
		ContentProcessorTestTool.assertLoadable(
				"/scheme/type/test-integer.yaml",
				IntegerType.class,
				CollectionContentParserException.class,
				field -> ""
				);
	}
	
	@Test
	void loadIntegerTypeWithoutError() throws IOException {
		ContentProcessorTestTool.assertLoadable(
				"/scheme/type/test-integer.yaml",
				IntegerType.class,
				field -> 10
				);
	}
	
	@Test
	void loadDecimalTypeWithError() throws IOException {
		ContentProcessorTestTool.assertLoadable(
				"/scheme/type/test-decimal.yaml",
				DecimalType.class,
				CollectionContentParserException.class,
				field -> ""
				);
	}

	@Test
	void loadDecimalTypeWithout() throws IOException {
		ContentProcessorTestTool.assertLoadable(
				"/scheme/type/test-decimal.yaml",
				DecimalType.class,
				field -> 10.5
				);
	}

	@Test
	void loadBooleanTypeWithError() throws IOException {
		ContentProcessorTestTool.assertLoadable(
				"/scheme/type/test-boolean.yaml",
				BooleanType.class,
				CollectionContentParserException.class,
				field -> ""
				);
	}
	
	@Test
	void loadBooleanTypeWithoutError() throws IOException {
		ContentProcessorTestTool.assertLoadable(
				"/scheme/type/test-boolean.yaml",
				BooleanType.class,
				field -> true
				);
	}

	@Test
	void loadUuidTypeWithError() throws IOException {
		ContentProcessorTestTool.assertLoadable(
				"/scheme/type/test-uuid.yaml",
				UUIDType.class,
				CollectionContentParserException.class,
				field -> "UUID"
				);
	}
	
	@Test
	void loadUuidTypeWithoutError() throws IOException {
		ContentProcessorTestTool.assertLoadable(
				"/scheme/type/test-uuid.yaml",
				UUIDType.class,
				field -> UUID.randomUUID().toString()
				);
	}

	@Test
	void loadEnumTypeWithError() throws IOException {
		ContentProcessorTestTool.assertLoadable(
				"/scheme/type/test-enum.yaml",
				EnumType.class,
				CollectionContentParserException.class,
				field -> UUID.randomUUID().toString()
				);
	}
	
	@Test
	void loadEnumTypeWithoutError() throws IOException {
		ContentProcessorTestTool.assertLoadable("/scheme/type/test-enum.yaml", EnumType.class, field -> {
			EnumType enumType = extractType(field, EnumType.class);
			
			if(enumType == null) return null;
			
			return enumType.getValues().iterator().next();
		});
	}
	
	@Test
	void loadDateTypeWithError() throws IOException {
		ContentProcessorTestTool.assertLoadable(
				"/scheme/type/test-date.yaml",
				DateType.class,
				CollectionContentParserException.class,
				field -> new Date()
				);
	}

	@Test
	void loadDateTypeWithoutError() throws IOException {
		ContentProcessorTestTool.assertLoadable(
				"/scheme/type/test-date.yaml",
				DateType.class,
				field -> LocalDate.now().toString()
				);
	}
	
	@Test
	void loadTimeTypeWithError() throws IOException {
		ContentProcessorTestTool.assertLoadable(
				"/scheme/type/test-time.yaml",
				TimeType.class,
				CollectionContentParserException.class,
				field -> "Time"
				);
	}

	@Test
	void loadTimeTypeWithoutError() throws IOException {
		ContentProcessorTestTool.assertLoadable(
				"/scheme/type/test-time.yaml",
				TimeType.class,
				field -> LocalTime.now().toString()
				);
	}

	@Test
	void loadDateTimeTypeWithError() throws IOException {
		ContentProcessorTestTool.assertLoadable(
				"/scheme/type/test-datetime.yaml",
				DateTimeType.class,
				CollectionContentParserException.class,
				field -> LocalDateTime.now().toString()
				);
	}
	
	@Test
	void loadDateTimeTypeWithoutError() throws IOException {
		ContentProcessorTestTool.assertLoadable(
				"/scheme/type/test-datetime.yaml",
				DateTimeType.class,
				field -> OffsetDateTime.now().toString()
				);
	}
	
	@Test
	void loadEmailTypeWithError() throws IOException {
		ContentProcessorTestTool.assertLoadable(
				"/scheme/type/test-email.yaml",
				EmailType.class,
				CollectionContentParserException.class,
				field -> "testexample.com"
				);
	}
	
	@Test
	void loadEmailTypeWithoutError() throws IOException {
		ContentProcessorTestTool.assertLoadable(
				"/scheme/type/test-email.yaml",
				EmailType.class,
				field -> "test@example.com"
				);
	}

	@Test
	void loadUrlTypeWithError() throws IOException {
		ContentProcessorTestTool.assertLoadable(
				"/scheme/type/test-url.yaml",
				URLType.class,
				CollectionContentParserException.class,
				field -> "google.com"
				);
	}
	
	@Test
	void loadUrlTypeWithoutError() throws IOException {
		ContentProcessorTestTool.assertLoadable(
				"/scheme/type/test-url.yaml",
				URLType.class,
				field -> "https://google.com"
				);
	}
	
	private <T extends FieldType> T extractType(FieldScheme field, Class<T> clazz) {
		FieldType type = field.getType();

		if (clazz.isInstance(type)) {
			return clazz.cast(type);
		}

		if (type instanceof ArrayType array && clazz.isInstance(array.getSubType())) {
			return clazz.cast(array.getSubType());
		}

		return null;
	}
	
}
