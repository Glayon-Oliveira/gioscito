package com.lmlasmo.gioscito;

import static org.junit.jupiter.api.Assumptions.assumeTrue;

import java.io.IOException;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.UUID;

import org.junit.jupiter.api.RepeatedTest;
import org.junit.jupiter.api.RepetitionInfo;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import com.lmlasmo.gioscito.core.content.CollectionContentValidationException;
import com.lmlasmo.gioscito.core.scheme.model.FieldConstraint;
import com.lmlasmo.gioscito.core.scheme.model.FieldScheme;
import com.lmlasmo.gioscito.core.scheme.model.FieldType;
import com.lmlasmo.gioscito.core.scheme.model.impl.ArrayType;
import com.lmlasmo.gioscito.core.scheme.model.impl.StructType;
import com.lmlasmo.gioscito.scheme.constraint.LengthConstraint;
import com.lmlasmo.gioscito.scheme.constraint.MaxConstraint;
import com.lmlasmo.gioscito.scheme.constraint.MinConstraint;
import com.lmlasmo.gioscito.scheme.constraint.SizeConstraint;
import com.lmlasmo.gioscito.scheme.type.BooleanType;
import com.lmlasmo.gioscito.scheme.type.DateTimeType;
import com.lmlasmo.gioscito.scheme.type.DateType;
import com.lmlasmo.gioscito.scheme.type.DecimalType;
import com.lmlasmo.gioscito.scheme.type.EmailType;
import com.lmlasmo.gioscito.scheme.type.IntegerType;
import com.lmlasmo.gioscito.scheme.type.StringType;
import com.lmlasmo.gioscito.scheme.type.TimeType;
import com.lmlasmo.gioscito.scheme.type.URLType;
import com.lmlasmo.gioscito.scheme.type.UUIDType;
import com.lmlasmo.gioscito.tool.ContentProcessorTestTool;

class ContentConstraintTest {

	@ParameterizedTest
	@ValueSource(classes = {
		StringType.class, BooleanType.class, IntegerType.class,
		DecimalType.class, DateType.class, TimeType.class,
		DateTimeType.class, EmailType.class, URLType.class,
		UUIDType.class, ArrayType.class, StructType.class
	})
	void validateNotNullConstraintWithViolation(Class<FieldType> clazz) throws IOException {
		ContentProcessorTestTool.assertLoadable(
				"/scheme/constraint/test-notnull.yaml",
				clazz,
				CollectionContentValidationException.class,
				field -> null);
	}
	
	@Test
	void validateNotNullConstraintWithoutViolation() throws IOException {
		ContentProcessorTestTool.assertLoadable(
				"/scheme/constraint/test-notnull.yaml",
				StringType.class,
				field -> ""
				);
	}
	
	@Test
	void validateNotBlankConstraintWithViolation() throws IOException {
		ContentProcessorTestTool.assertLoadable(
				"/scheme/constraint/test-notblank.yaml",
				StringType.class,
				CollectionContentValidationException.class,
				field -> ""
				);
	}
	
	@Test
	void validateNotBlankConstraintWithoutViolation() throws IOException {
		ContentProcessorTestTool.assertLoadable(
				"/scheme/constraint/test-notblank.yaml",
				StringType.class,
				field -> "A"
				);
	}
	
	@Test
	void validateMaxConstraintWithViolation() throws IOException {
		ContentProcessorTestTool.assertLoadable(
				"/scheme/constraint/test-max.yaml",
				IntegerType.class,
				CollectionContentValidationException.class,
				field -> {
					MaxConstraint max = extractConstraint(field, MaxConstraint.class);
				
					return max.getValue().longValue() + 1;
				});
	}
	
	@Test
	void validateMaxConstraintWithoutViolation() throws IOException {
		ContentProcessorTestTool.assertLoadable(
				"/scheme/constraint/test-max.yaml",
				IntegerType.class,
				field -> {
					MaxConstraint max = extractConstraint(field, MaxConstraint.class);
				
					return max.getValue().longValue() - 1;
				});
	}

	@Test
	void validateMinConstraintWithViolation() throws IOException {
		ContentProcessorTestTool.assertLoadable(
				"/scheme/constraint/test-min.yaml",
				IntegerType.class,
				CollectionContentValidationException.class,
				field -> {
					MinConstraint min = extractConstraint(field, MinConstraint.class);
					
					return min.getValue().longValue() - 1;
				});
	}
	
	@Test
	void validateMinConstraintWithoutViolation() throws IOException {
		ContentProcessorTestTool.assertLoadable(
				"/scheme/constraint/test-min.yaml",
				IntegerType.class,
				field -> {
					MinConstraint min = extractConstraint(field, MinConstraint.class);
					
					return min.getValue().longValue();
				});
	}

	@RepeatedTest(2)
	void validateSizeConstraintWithViolation(RepetitionInfo info) throws IOException {
		ContentProcessorTestTool.assertLoadable(
				"/scheme/constraint/test-size.yaml",
				StringType.class,
				CollectionContentValidationException.class,
				field -> {
					SizeConstraint size = extractConstraint(field, SizeConstraint.class);
					
					StringBuilder value = new StringBuilder();
					
					if(info.getCurrentRepetition() == 1) {
						if(size.getMin() == 0) assumeTrue(false);
					}else if(info.getCurrentRepetition() == 2) {
						if(size.getMax() > 0) {
							for(int cc = 0; cc <= size.getMax()+1; cc++) {
								value.append(new Random().nextInt(0, 9));
							}
						}else {
							assumeTrue(false);
						}
					}
					
					return value.toString();
				});
	}
	
	@Test
	void validateSizeConstraintWithoutViolation() throws IOException {
		ContentProcessorTestTool.assertLoadable(
				"/scheme/constraint/test-size.yaml",
				StringType.class,
				field -> {
					SizeConstraint size = extractConstraint(field, SizeConstraint.class);
					
					StringBuilder value = new StringBuilder();
					
					for(int cc = 0; cc <= size.getMin(); cc++) {
						value.append(new Random().nextInt(0, 9));
					}
					
					return value.toString();
				});
	}
	
	@Test
	void validateLengthConstraintWithViolation() throws IOException {
		ContentProcessorTestTool.assertLoadable(
				"/scheme/constraint/test-length.yaml",
				ArrayType.class,
				CollectionContentValidationException.class,
				field -> {
					LengthConstraint length = extractConstraint(field, LengthConstraint.class);
					
					List<String> values = new ArrayList<>();
					
					for(int cc = 0; cc <= length.getMax(); cc++) {
						values.add("Nª "+cc);
					}
					
					return values;
				});
	}
	
	@Test
	void validateLengthConstraintWithoutViolation() throws IOException {
		ContentProcessorTestTool.assertLoadable(
				"/scheme/constraint/test-length.yaml",
				ArrayType.class,
				field -> {
					LengthConstraint length = extractConstraint(field, LengthConstraint.class);
					
					List<String> values = new ArrayList<>();
					
					for(int cc = 0; cc < length.getMax(); cc++) {
						values.add("Nª "+cc);
					}
					
					return values;
				});
	}
	
	@Test
	void validateFutureConstraintWithViolation() throws IOException {
		ContentProcessorTestTool.assertLoadable(
				"/scheme/constraint/test-future.yaml",
				DateTimeType.class,
				CollectionContentValidationException.class,
				field -> LocalDateTime.now().minusMinutes(1)
				);
	}
	
	@Test
	void validateFutureConstraintWithoutViolation() throws IOException {
		ContentProcessorTestTool.assertLoadable(
				"/scheme/constraint/test-future.yaml",
				DateTimeType.class,
				field -> LocalDateTime.now().plusMinutes(1)
				);
	}

	@Test
	void validatePastConstraintWithViolation() throws IOException {
		ContentProcessorTestTool.assertLoadable(
				"/scheme/constraint/test-past.yaml",
				DateTimeType.class,
				CollectionContentValidationException.class,
				field -> LocalDateTime.now().plusMinutes(1)
				);
	}
	
	@Test
	void validatePastConstraintWithoutViolation() throws IOException {
		ContentProcessorTestTool.assertLoadable(
				"/scheme/constraint/test-past.yaml",
				DateTimeType.class,
				field -> LocalDateTime.now().minusMinutes(1)
				);
	}
	
	@Test
	void validateRegexConstraintWithViolation() throws IOException {
		ContentProcessorTestTool.assertLoadable(
				"/scheme/constraint/test-regex.yaml",
				StringType.class,
				CollectionContentValidationException.class,
				field -> UUID.randomUUID().toString()
				);
	}
	
	@Test
	void validateRegexConstraintWithoutViolation() throws IOException {
		ContentProcessorTestTool.assertLoadable(
				"/scheme/constraint/test-regex.yaml",
				StringType.class,
				field -> "ABC-1234"
				);
	}
	
	private <T extends FieldConstraint> T extractConstraint(FieldScheme field, Class<T> target) {
		return field.getConstraints().stream()
				.filter(target::isInstance)
				.map(target::cast)
				.findFirst()
				.get();
	}
	
}
