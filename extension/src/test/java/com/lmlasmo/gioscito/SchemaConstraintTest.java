package com.lmlasmo.gioscito;

import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.util.function.Predicate;

import org.junit.jupiter.api.Test;

import com.lmlasmo.gioscito.core.schema.model.FieldConstraint;
import com.lmlasmo.gioscito.core.schema.model.FullSchema;
import com.lmlasmo.gioscito.schema.constraint.FutureConstraint;
import com.lmlasmo.gioscito.schema.constraint.LengthConstraint;
import com.lmlasmo.gioscito.schema.constraint.MaxConstraint;
import com.lmlasmo.gioscito.schema.constraint.MinConstraint;
import com.lmlasmo.gioscito.schema.constraint.NotNullConstraint;
import com.lmlasmo.gioscito.schema.constraint.PastConstraint;
import com.lmlasmo.gioscito.schema.constraint.RegexConstraint;
import com.lmlasmo.gioscito.schema.constraint.SizeConstraint;
import com.lmlasmo.gioscito.tool.SchemaTestTool;

class SchemaConstraintTest {

	private SchemaTestTool schemaTestTool = new SchemaTestTool();
	
	@Test
	void loadNotNullConstraint() throws IOException {
		FullSchema fullSchema = schemaTestTool.loadSchema("/schema/constraint/test-notnull.yaml");

		assertTrue(hasConstraint(fullSchema, constraintMatcher(NotNullConstraint.class)));
	}
	
	@Test
	void loadMaxConstraint() throws IOException {
		FullSchema fullSchema = schemaTestTool.loadSchema("/schema/constraint/test-max.yaml");

		assertTrue(hasConstraint(fullSchema, constraintMatcher(MaxConstraint.class)));
	}
	
	@Test
	void loadMinConstraint() throws IOException {
		FullSchema fullSchema = schemaTestTool.loadSchema("/schema/constraint/test-min.yaml");

		assertTrue(hasConstraint(fullSchema, constraintMatcher(MinConstraint.class)));
	}
	
	@Test
	void loadSizeConstraint() throws IOException {
		FullSchema fullSchema = schemaTestTool.loadSchema("/schema/constraint/test-size.yaml");

		assertTrue(hasConstraint(fullSchema, constraintMatcher(SizeConstraint.class)));
	}
	
	@Test
	void loadLengthConstraint() throws IOException {
		FullSchema fullSchema = schemaTestTool.loadSchema("/schema/constraint/test-length.yaml");

		assertTrue(hasConstraint(fullSchema, constraintMatcher(LengthConstraint.class)));
	}
	
	@Test
	void loadFutureConstraint() throws IOException {
		FullSchema fullSchema = schemaTestTool.loadSchema("/schema/constraint/test-future.yaml");

		assertTrue(hasConstraint(fullSchema, constraintMatcher(FutureConstraint.class)));
	}
	
	@Test
	void loadPastConstraint() throws IOException {
		FullSchema fullSchema = schemaTestTool.loadSchema("/schema/constraint/test-past.yaml");

		assertTrue(hasConstraint(fullSchema, constraintMatcher(PastConstraint.class)));
	}
	
	@Test
	void loadRegexConstraint() throws IOException {
		FullSchema fullSchema = schemaTestTool.loadSchema("/schema/constraint/test-regex.yaml");

		assertTrue(hasConstraint(fullSchema, constraintMatcher(RegexConstraint.class)));
	}
	
	private Predicate<FieldConstraint> constraintMatcher(Class<?> clazz) {
		return fc -> clazz.isInstance(fc);
	}

	private boolean hasConstraint(FullSchema fullSchema, Predicate<FieldConstraint> matcher) {
		boolean collections = fullSchema.getCollections().stream()
			.flatMap(c -> c.getFields().stream())
			.flatMap(f -> f.getConstraints().stream())
			.anyMatch(matcher);

		boolean structs = fullSchema.getStructs().stream()
			.flatMap(c -> c.getFields().stream())
			.flatMap(f -> f.getConstraints().stream())
			.anyMatch(matcher);

		return collections || structs;
	}
	
}
