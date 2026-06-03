package com.lmlasmo.gioscito;

import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.util.function.Predicate;

import org.junit.jupiter.api.Test;

import com.lmlasmo.gioscito.core.scheme.model.FieldConstraint;
import com.lmlasmo.gioscito.core.scheme.model.FullScheme;
import com.lmlasmo.gioscito.scheme.constraint.FutureConstraint;
import com.lmlasmo.gioscito.scheme.constraint.LengthConstraint;
import com.lmlasmo.gioscito.scheme.constraint.MaxConstraint;
import com.lmlasmo.gioscito.scheme.constraint.MinConstraint;
import com.lmlasmo.gioscito.scheme.constraint.NotNullConstraint;
import com.lmlasmo.gioscito.scheme.constraint.PastConstraint;
import com.lmlasmo.gioscito.scheme.constraint.RegexConstraint;
import com.lmlasmo.gioscito.scheme.constraint.SizeConstraint;
import com.lmlasmo.gioscito.tool.SchemeTestTool;

class SchemeConstraintTest {

	private SchemeTestTool schemeTestTool = new SchemeTestTool();
	
	@Test
	void loadNotNullConstraint() throws IOException {
		FullScheme fullScheme = schemeTestTool.loadScheme("/scheme/constraint/test-notnull.yaml");

		assertTrue(hasConstraint(fullScheme, constraintMatcher(NotNullConstraint.class)));
	}
	
	@Test
	void loadMaxConstraint() throws IOException {
		FullScheme fullScheme = schemeTestTool.loadScheme("/scheme/constraint/test-max.yaml");

		assertTrue(hasConstraint(fullScheme, constraintMatcher(MaxConstraint.class)));
	}
	
	@Test
	void loadMinConstraint() throws IOException {
		FullScheme fullScheme = schemeTestTool.loadScheme("/scheme/constraint/test-min.yaml");

		assertTrue(hasConstraint(fullScheme, constraintMatcher(MinConstraint.class)));
	}
	
	@Test
	void loadSizeConstraint() throws IOException {
		FullScheme fullScheme = schemeTestTool.loadScheme("/scheme/constraint/test-size.yaml");

		assertTrue(hasConstraint(fullScheme, constraintMatcher(SizeConstraint.class)));
	}
	
	@Test
	void loadLengthConstraint() throws IOException {
		FullScheme fullScheme = schemeTestTool.loadScheme("/scheme/constraint/test-length.yaml");

		assertTrue(hasConstraint(fullScheme, constraintMatcher(LengthConstraint.class)));
	}
	
	@Test
	void loadFutureConstraint() throws IOException {
		FullScheme fullScheme = schemeTestTool.loadScheme("/scheme/constraint/test-future.yaml");

		assertTrue(hasConstraint(fullScheme, constraintMatcher(FutureConstraint.class)));
	}
	
	@Test
	void loadPastConstraint() throws IOException {
		FullScheme fullScheme = schemeTestTool.loadScheme("/scheme/constraint/test-past.yaml");

		assertTrue(hasConstraint(fullScheme, constraintMatcher(PastConstraint.class)));
	}
	
	@Test
	void loadRegexConstraint() throws IOException {
		FullScheme fullScheme = schemeTestTool.loadScheme("/scheme/constraint/test-regex.yaml");

		assertTrue(hasConstraint(fullScheme, constraintMatcher(RegexConstraint.class)));
	}
	
	private Predicate<FieldConstraint> constraintMatcher(Class<?> clazz) {
		return fc -> clazz.isInstance(fc);
	}

	private boolean hasConstraint(FullScheme fullScheme, Predicate<FieldConstraint> matcher) {
		boolean collections = fullScheme.getCollections().stream()
			.flatMap(c -> c.getFields().stream())
			.flatMap(f -> f.getConstraints().stream())
			.anyMatch(matcher);

		boolean structs = fullScheme.getStructs().stream()
			.flatMap(c -> c.getFields().stream())
			.flatMap(f -> f.getConstraints().stream())
			.anyMatch(matcher);

		return collections || structs;
	}
	
}
