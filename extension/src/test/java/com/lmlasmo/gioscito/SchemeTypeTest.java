package com.lmlasmo.gioscito;

import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.util.function.Predicate;

import org.junit.jupiter.api.Test;

import com.lmlasmo.gioscito.core.scheme.model.FieldScheme;
import com.lmlasmo.gioscito.core.scheme.model.FieldType;
import com.lmlasmo.gioscito.core.scheme.model.FullScheme;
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
import com.lmlasmo.gioscito.tool.SchemeTestTool;

class SchemeTypeTest {

	private SchemeTestTool schemeTestTool = new SchemeTestTool();
	
	@Test
	void loadStringType() throws IOException {
		FullScheme fullScheme = schemeTestTool.loadScheme("/scheme/type/test-string.yaml");

		assertTrue(hasType(fullScheme, typeMatcher(StringType.class)));
	}

	@Test
	void loadIntegerType() throws IOException {
		FullScheme fullScheme = schemeTestTool.loadScheme("/scheme/type/test-integer.yaml");

		assertTrue(hasType(fullScheme, typeMatcher(IntegerType.class)));
	}

	@Test
	void loadDecimalType() throws IOException {
		FullScheme fullScheme = schemeTestTool.loadScheme("/scheme/type/test-decimal.yaml");

		assertTrue(hasType(fullScheme, typeMatcher(DecimalType.class)));
	}

	@Test
	void loadBooleanType() throws IOException {
		FullScheme fullScheme = schemeTestTool.loadScheme("/scheme/type/test-boolean.yaml");

		assertTrue(hasType(fullScheme, typeMatcher(BooleanType.class)));
	}

	@Test
	void loadUuidType() throws IOException {
		FullScheme fullScheme = schemeTestTool.loadScheme("/scheme/type/test-uuid.yaml");

		assertTrue(hasType(fullScheme, typeMatcher(UUIDType.class)));
	}

	@Test
	void loadEnumType() throws IOException {
		FullScheme fullScheme = schemeTestTool.loadScheme("/scheme/type/test-enum.yaml");

		assertTrue(hasType(fullScheme, typeMatcher(EnumType.class)));
	}
	
	@Test
	void loadDateType() throws IOException {
		FullScheme fullScheme = schemeTestTool.loadScheme("/scheme/type/test-date.yaml");

		assertTrue(hasType(fullScheme, typeMatcher(DateType.class)));
	}
	
	@Test
	void loadTimeType() throws IOException {
		FullScheme fullScheme = schemeTestTool.loadScheme("/scheme/type/test-time.yaml");

		assertTrue(hasType(fullScheme, typeMatcher(TimeType.class)));
	}
	
	@Test
	void loadDateTimeType() throws IOException {
		FullScheme fullScheme = schemeTestTool.loadScheme("/scheme/type/test-datetime.yaml");

		assertTrue(hasType(fullScheme, typeMatcher(DateTimeType.class)));
	}
	
	@Test
	void loadEmailType() throws IOException {
		FullScheme fullScheme = schemeTestTool.loadScheme("/scheme/type/test-email.yaml");

		assertTrue(hasType(fullScheme, typeMatcher(EmailType.class)));
	}
	
	@Test
	void loadUrlType() throws IOException {
		FullScheme fullScheme = schemeTestTool.loadScheme("/scheme/type/test-url.yaml");

		assertTrue(hasType(fullScheme, typeMatcher(URLType.class)));
	}
	
	private Predicate<FieldType> typeMatcher(Class<?> clazz) {
		return tp -> {
			boolean isInstance = clazz.isInstance(tp);

			boolean isArray = tp instanceof ArrayType array
				&& clazz.isInstance(array.getSubType());

			return isInstance || isArray;
		};
	}

	private boolean hasType(FullScheme fullScheme, Predicate<FieldType> matcher) {
		boolean collections = fullScheme.getCollections().stream()
			.flatMap(c -> c.getFields().stream())
			.map(FieldScheme::getType)
			.anyMatch(matcher);

		boolean structs = fullScheme.getStructs().stream()
			.flatMap(c -> c.getFields().stream())
			.map(FieldScheme::getType)
			.anyMatch(matcher);

		return collections && structs;
	}
	
}
