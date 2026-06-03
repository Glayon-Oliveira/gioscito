package com.lmlasmo.gioscito;

import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.util.function.Predicate;

import org.junit.jupiter.api.Test;

import com.lmlasmo.gioscito.core.schema.model.FieldSchema;
import com.lmlasmo.gioscito.core.schema.model.FieldType;
import com.lmlasmo.gioscito.core.schema.model.FullSchema;
import com.lmlasmo.gioscito.core.schema.ArrayType;
import com.lmlasmo.gioscito.schema.type.BooleanType;
import com.lmlasmo.gioscito.schema.type.DateTimeType;
import com.lmlasmo.gioscito.schema.type.DateType;
import com.lmlasmo.gioscito.schema.type.DecimalType;
import com.lmlasmo.gioscito.schema.type.EmailType;
import com.lmlasmo.gioscito.schema.type.EnumType;
import com.lmlasmo.gioscito.schema.type.IntegerType;
import com.lmlasmo.gioscito.schema.type.StringType;
import com.lmlasmo.gioscito.schema.type.TimeType;
import com.lmlasmo.gioscito.schema.type.URLType;
import com.lmlasmo.gioscito.schema.type.UUIDType;
import com.lmlasmo.gioscito.tool.SchemaTestTool;

class SchemaTypeTest {

	private SchemaTestTool schemaTestTool = new SchemaTestTool();
	
	@Test
	void loadStringType() throws IOException {
		FullSchema fullSchema = schemaTestTool.loadSchema("/schema/type/test-string.yaml");

		assertTrue(hasType(fullSchema, typeMatcher(StringType.class)));
	}

	@Test
	void loadIntegerType() throws IOException {
		FullSchema fullSchema = schemaTestTool.loadSchema("/schema/type/test-integer.yaml");

		assertTrue(hasType(fullSchema, typeMatcher(IntegerType.class)));
	}

	@Test
	void loadDecimalType() throws IOException {
		FullSchema fullSchema = schemaTestTool.loadSchema("/schema/type/test-decimal.yaml");

		assertTrue(hasType(fullSchema, typeMatcher(DecimalType.class)));
	}

	@Test
	void loadBooleanType() throws IOException {
		FullSchema fullSchema = schemaTestTool.loadSchema("/schema/type/test-boolean.yaml");

		assertTrue(hasType(fullSchema, typeMatcher(BooleanType.class)));
	}

	@Test
	void loadUuidType() throws IOException {
		FullSchema fullSchema = schemaTestTool.loadSchema("/schema/type/test-uuid.yaml");

		assertTrue(hasType(fullSchema, typeMatcher(UUIDType.class)));
	}

	@Test
	void loadEnumType() throws IOException {
		FullSchema fullSchema = schemaTestTool.loadSchema("/schema/type/test-enum.yaml");

		assertTrue(hasType(fullSchema, typeMatcher(EnumType.class)));
	}
	
	@Test
	void loadDateType() throws IOException {
		FullSchema fullSchema = schemaTestTool.loadSchema("/schema/type/test-date.yaml");

		assertTrue(hasType(fullSchema, typeMatcher(DateType.class)));
	}
	
	@Test
	void loadTimeType() throws IOException {
		FullSchema fullSchema = schemaTestTool.loadSchema("/schema/type/test-time.yaml");

		assertTrue(hasType(fullSchema, typeMatcher(TimeType.class)));
	}
	
	@Test
	void loadDateTimeType() throws IOException {
		FullSchema fullSchema = schemaTestTool.loadSchema("/schema/type/test-datetime.yaml");

		assertTrue(hasType(fullSchema, typeMatcher(DateTimeType.class)));
	}
	
	@Test
	void loadEmailType() throws IOException {
		FullSchema fullSchema = schemaTestTool.loadSchema("/schema/type/test-email.yaml");

		assertTrue(hasType(fullSchema, typeMatcher(EmailType.class)));
	}
	
	@Test
	void loadUrlType() throws IOException {
		FullSchema fullSchema = schemaTestTool.loadSchema("/schema/type/test-url.yaml");

		assertTrue(hasType(fullSchema, typeMatcher(URLType.class)));
	}
	
	private Predicate<FieldType> typeMatcher(Class<?> clazz) {
		return tp -> {
			boolean isInstance = clazz.isInstance(tp);

			boolean isArray = tp instanceof ArrayType array
				&& clazz.isInstance(array.getSubType());

			return isInstance || isArray;
		};
	}

	private boolean hasType(FullSchema fullSchema, Predicate<FieldType> matcher) {
		boolean collections = fullSchema.getCollections().stream()
			.flatMap(c -> c.getFields().stream())
			.map(FieldSchema::getType)
			.anyMatch(matcher);

		boolean structs = fullSchema.getStructs().stream()
			.flatMap(c -> c.getFields().stream())
			.map(FieldSchema::getType)
			.anyMatch(matcher);

		return collections && structs;
	}
	
}
