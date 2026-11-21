package com.lmlasmo.gioscito;

import static org.assertj.core.api.Assertions.assertThatCollection;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.util.List;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.RepeatedTest;
import org.junit.jupiter.api.RepetitionInfo;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestInstance;
import org.junit.jupiter.api.TestInstance.Lifecycle;

import com.lmlasmo.gioscito.core.flow.InputInterceptor;
import com.lmlasmo.gioscito.core.flow.content.ContentDefinition;
import com.lmlasmo.gioscito.core.flow.content.FieldValidationError;
import com.lmlasmo.gioscito.core.flow.content.update.AppendSetterElement;
import com.lmlasmo.gioscito.core.flow.content.update.IndexSetterElement;
import com.lmlasmo.gioscito.core.flow.content.update.MapSetterElement;
import com.lmlasmo.gioscito.core.flow.content.update.SetterElement;
import com.lmlasmo.gioscito.core.flow.content.update.SetterUpdateContent;
import com.lmlasmo.gioscito.core.flow.content.update.UpdateContent;
import com.lmlasmo.gioscito.core.flow.content.update.ValueSetterElement;
import com.lmlasmo.gioscito.core.schema.CollectionSchema;
import com.lmlasmo.gioscito.core.schema.FullSchema;
import com.lmlasmo.gioscito.core.schema.PipeSchema;
import com.lmlasmo.gioscito.core.schema.PipeStep;
import com.lmlasmo.gioscito.flow.ExecutionMetadata;
import com.lmlasmo.gioscito.flow.SimpleReactiveSingler;
import com.lmlasmo.gioscito.schema.property.support.UpdateNotAllowedException;
import com.lmlasmo.gioscito.schema.property.support.UpdatedInputInterceptorFactory;
import com.lmlasmo.gioscito.tool.ContextTestTool;
import com.lmlasmo.gioscito.tool.SchemaTestTool;

@TestInstance(Lifecycle.PER_CLASS)
public class UpdatedPropertyTest {
	
	FullSchema schema;
	UpdatedInputInterceptorFactory factory = new UpdatedInputInterceptorFactory();
	
	@BeforeAll
	void setup() throws IOException {
		schema = SchemaTestTool.loadSchema("/schema/property/test-updated.yaml");
	}
	
	@AfterEach
	void down() {
		ContextTestTool.clearRepository();
	}

	@Test
	void shouldLockUpdatedOnSimpleField() {
		UpdateNotAllowedException exception = shouldThrowException("lock_updated_with_simple_field", "simple_field");
		
		List<FieldValidationError> errors = exception.getFailedResults()
				.stream()
				.flatMap(r -> r.getErrors().stream())
				.toList();
		
		assertThatCollection(errors)
		.isNotEmpty()
		.anyMatch(e -> e.getName().equals("simple_field"));
	}
	
	@Test
	void shouldLockUpdatedOnStructField() {
		UpdateNotAllowedException exception = shouldThrowException("lock_updated_with_struct_field", "struct_field");
		
		List<FieldValidationError> errors = exception.getFailedResults()
				.stream()
				.flatMap(r -> r.getErrors().stream())
				.toList();
		
		assertThatCollection(errors)
		.isNotEmpty()
		.anyMatch(e -> e.getName().equals("struct_field"));
	}
	
	@RepeatedTest(2)
	void shouldLockUpdatedInStructField(RepetitionInfo info) {
		String fieldName = info.getCurrentRepetition() == 1
				? "struct_field"
				: "struct_field.simple_field";
		
		UpdateNotAllowedException exception = shouldThrowException("lock_updated_in_struct_field", fieldName);
		
		List<FieldValidationError> errors = exception.getFailedResults()
				.stream()
				.flatMap(r -> r.getErrors().stream())
				.toList();
		
		assertThatCollection(errors)
		.isNotEmpty()
		.map(FieldValidationError::getName)
		.contains("struct_field.simple_field");
	}
	
	@RepeatedTest(3)
	void shouldLockUpdatedOnArrayField(RepetitionInfo info) {
		SetterElement element;
		
		if(info.getCurrentRepetition() == 1) {
			element = new ValueSetterElement<>(null);
		}else if(info.getCurrentRepetition() == 2) {
			element = new IndexSetterElement(0, new MapSetterElement());
		}else {
			element = new AppendSetterElement(new MapSetterElement());
		}
		
		UpdateNotAllowedException exception = shouldThrowException("lock_updated_with_array_field", "array_field", element);
		
		List<FieldValidationError> errors = exception.getFailedResults()
				.stream()
				.flatMap(r -> r.getErrors().stream())
				.toList();
		
		assertThatCollection(errors)
		.isNotEmpty()
		.map(FieldValidationError::getName)
		.contains("array_field");
	}
	
	@RepeatedTest(3)
	void shouldNotLockUpdatedOnNormalField(RepetitionInfo info) {
		String collectionName = info.getCurrentRepetition() == 1
				? "lock_updated_with_simple_field"
				: info.getCurrentRepetition() == 2
					? "lock_updated_with_struct_field"
					: "lock_updated_with_array_field";
		
		CollectionSchema collection = findCollection(collectionName);
		
		assertNotNull(collection);
		assertTrue(factory.supports(collection, (PipeSchema) null));
		assertTrue(factory.supports(collection, (PipeStep) null));
		
		InputInterceptor interceptor = factory.create(collection, (PipeSchema) null);
		
		SetterUpdateContent setterContent = new SetterUpdateContent();
		setterContent.put("normal_field", new ValueSetterElement<>(null));
		
		UpdateContent update = new UpdateContent(setterContent);
		
		SimpleReactiveSingler<? extends ContentDefinition> singler = new SimpleReactiveSingler<>();
		singler = (SimpleReactiveSingler<? extends ContentDefinition>) interceptor.intecept(singler);
		
		ExecutionMetadata execMetadata = singler.getPipe().apply(ExecutionMetadata.newInstance(update));
		
		assertNull(execMetadata.getError());
	}
	
	UpdateNotAllowedException shouldThrowException(String collectionName, String fieldName) {
		return shouldThrowException(collectionName, fieldName, new ValueSetterElement<>(null));
	}
	
	UpdateNotAllowedException shouldThrowException(String collectionName, String fieldName, SetterElement value) {
		CollectionSchema collection = findCollection(collectionName);
		
		assertNotNull(collection);
		assertTrue(factory.supports(collection, (PipeSchema) null));
		assertTrue(factory.supports(collection, (PipeStep) null));
		
		InputInterceptor interceptor = factory.create(collection, (PipeSchema) null);
		
		SetterUpdateContent setterContent = new SetterUpdateContent();
		setterContent.put(fieldName, new ValueSetterElement<>(null));
		
		UpdateContent update = new UpdateContent(setterContent);
		
		SimpleReactiveSingler<? extends ContentDefinition> singler = new SimpleReactiveSingler<>();
		singler = (SimpleReactiveSingler<? extends ContentDefinition>) interceptor.intecept(singler);
		
		ExecutionMetadata execMetadata = singler.getPipe().apply(ExecutionMetadata.newInstance(update));
		
		return assertInstanceOf(UpdateNotAllowedException.class, execMetadata.getError());
	}
	
	CollectionSchema findCollection(String name) {
		return schema.getCollections()
				.stream()
				.filter(c -> c.getName().equals(name))
				.findFirst()
				.orElse(null);
	}
	
}
