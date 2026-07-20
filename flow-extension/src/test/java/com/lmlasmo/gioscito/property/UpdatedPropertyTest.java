package com.lmlasmo.gioscito.property;

import static org.assertj.core.api.Assertions.assertThatCollection;
import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.junit.jupiter.api.RepeatedTest;
import org.junit.jupiter.api.RepetitionInfo;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestInstance;
import org.junit.jupiter.api.TestInstance.Lifecycle;

import com.lmlasmo.gioscito.AbstractFlowTest;
import com.lmlasmo.gioscito.core.content.Content;
import com.lmlasmo.gioscito.core.content.model.FieldValidationError;
import com.lmlasmo.gioscito.core.flow.CollectionOperationExecutorMap;
import com.lmlasmo.gioscito.core.flow.crud.update.AppendSetterElement;
import com.lmlasmo.gioscito.core.flow.crud.update.ArraySetterElement;
import com.lmlasmo.gioscito.core.flow.crud.update.IndexSetterElement;
import com.lmlasmo.gioscito.core.flow.crud.update.MapSetterElement;
import com.lmlasmo.gioscito.core.flow.crud.update.SetterUpdateContent;
import com.lmlasmo.gioscito.core.flow.crud.update.UpdateContent;
import com.lmlasmo.gioscito.core.flow.crud.update.ValueSetterElement;
import com.lmlasmo.gioscito.core.scheme.model.FullScheme;
import com.lmlasmo.gioscito.scheme.property.support.UpdateNotAllowedException;
import com.lmlasmo.gioscito.tool.FlowExecutionTestTool;

@TestInstance(Lifecycle.PER_CLASS)
public class UpdatedPropertyTest extends AbstractFlowTest {

	@Test
	void shouldLockUpdatedOnSimpleField() throws Throwable {
		FullScheme scheme = schemeTestTool.loadScheme("/scheme/property/test-updated.yaml");
		CollectionOperationExecutorMap executor = flowTestTool.executorMap(scheme, contentTestTool);
		
		String collectionName = "lock_updated_with_simple_field";
		
		Content created = FlowExecutionTestTool.create(
				collectionName,
				new HashMap<>(),
				executor);
		
		SetterUpdateContent setterContent = new SetterUpdateContent();
		setterContent.put("simple_field", new ValueSetterElement<>(null));
		
		UpdateContent updateContent = new UpdateContent(setterContent);
		
		UpdateNotAllowedException exception = assertThrows(
				UpdateNotAllowedException.class,
				() -> FlowExecutionTestTool.update(
						collectionName,
						created.getValue("id").toString(),
						updateContent,
						executor
						)
				);
		
		List<FieldValidationError> errors = exception.getFailedResults()
				.stream()
				.flatMap(r -> r.getErrors().stream())
				.toList();
		
		assertThatCollection(errors)
		.isNotEmpty()
		.anyMatch(e -> e.getName().equals("simple_field"));
	}
	
	@Test
	void shouldLockUpdatedOnStructField() throws Throwable {
		FullScheme scheme = schemeTestTool.loadScheme("/scheme/property/test-updated.yaml");
		CollectionOperationExecutorMap executor = flowTestTool.executorMap(scheme, contentTestTool);
		
		String collectionName = "lock_updated_with_struct_field";
		
		Content created = FlowExecutionTestTool.create(
				collectionName,
				new HashMap<>(),
				executor);
		
		SetterUpdateContent setterContent = new SetterUpdateContent();
		setterContent.put("struct_field", new ValueSetterElement<>(null));
		
		UpdateContent updateContent = new UpdateContent(setterContent);
		
		UpdateNotAllowedException exception = assertThrows(
				UpdateNotAllowedException.class,
				() -> FlowExecutionTestTool.update(
						collectionName,
						created.getValue("id").toString(),
						updateContent,
						executor
						)
				);
		
		List<FieldValidationError> errors = exception.getFailedResults()
				.stream()
				.flatMap(r -> r.getErrors().stream())
				.toList();
		
		assertThatCollection(errors)
		.isNotEmpty()
		.anyMatch(e -> e.getName().equals("struct_field"));
	}
	
	@RepeatedTest(2)
	void shouldLockUpdatedInStructField(RepetitionInfo info) throws Throwable {
		FullScheme scheme = schemeTestTool.loadScheme("/scheme/property/test-updated.yaml");
		CollectionOperationExecutorMap executor = flowTestTool.executorMap(scheme, contentTestTool);
		
		String collectionName = "lock_updated_in_struct_field";
		
		Content created = FlowExecutionTestTool.create(
				collectionName,
				new HashMap<>(),
				executor);
		
		SetterUpdateContent setterContent = new SetterUpdateContent();
		setterContent.put(
				info.getCurrentRepetition() == 1
					? "struct_field"
					: "struct_field.simple_field",
				new ValueSetterElement<>(null)
				);
		
		UpdateContent updateContent = new UpdateContent(setterContent);
		
		UpdateNotAllowedException exception = assertThrows(
				UpdateNotAllowedException.class,
				() -> FlowExecutionTestTool.update(
						collectionName,
						created.getValue("id").toString(),
						updateContent,
						executor
						)
				);
		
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
	void shouldLockUpdatedOnArrayField(RepetitionInfo info) throws Throwable {
		FullScheme scheme = schemeTestTool.loadScheme("/scheme/property/test-updated.yaml");
		CollectionOperationExecutorMap executor = flowTestTool.executorMap(scheme, contentTestTool);
		
		String collectionName = "lock_updated_with_array_field";
		
		Content created = FlowExecutionTestTool.create(
				collectionName,
				new HashMap<>(),
				executor);
		
		SetterUpdateContent setterContent = new SetterUpdateContent();
		
		if(info.getCurrentRepetition() == 1) {
			setterContent.put("array_field", new ValueSetterElement<>(null));
		}else if(info.getCurrentRepetition() == 2) {
			setterContent.put(
				"array_field",
				new IndexSetterElement(0,
					new MapSetterElement(
						Map.of(
							"normal_field",
							new ValueSetterElement<>(null)
							)
						)
					)
				);
		}else {
			setterContent.put(
				"array_field",
				new AppendSetterElement(new MapSetterElement(
						Map.of(
							"normal_field",
							new ValueSetterElement<>(null)
							)
						))
				);
		}
		
		UpdateContent updateContent = new UpdateContent(setterContent);
		
		UpdateNotAllowedException exception = assertThrows(
				UpdateNotAllowedException.class,
				() -> FlowExecutionTestTool.update(
						collectionName,
						created.getValue("id").toString(),
						updateContent,
						executor
						)
				);
		
		List<FieldValidationError> errors = exception.getFailedResults()
				.stream()
				.flatMap(r -> r.getErrors().stream())
				.toList();
		
		assertThatCollection(errors)
		.isNotEmpty()
		.map(FieldValidationError::getName)
		.contains(info.getCurrentRepetition() == 2 ? "array_field.normal_field" : "array_field");
	}
	
	@Test
	void shouldLockUpdatedInArrayField() throws Throwable {
		FullScheme scheme = schemeTestTool.loadScheme("/scheme/property/test-updated.yaml");
		CollectionOperationExecutorMap executor = flowTestTool.executorMap(scheme, contentTestTool);
		
		String collectionName = "lock_updated_in_array_field";
		
		Content created = FlowExecutionTestTool.create(
				collectionName,
				Map.of(
					"array_field",
					List.of(
						Map.of()
						)
					),
				executor);
		
		SetterUpdateContent setterContent = new SetterUpdateContent();
		setterContent.put(
				"array_field",
				new IndexSetterElement(0,
					new MapSetterElement(
						Map.of("simple_field", new ValueSetterElement<>(null))
						)
					)
				);
		
		UpdateContent updateContent = new UpdateContent(setterContent);
		
		UpdateNotAllowedException exception = assertThrows(
				UpdateNotAllowedException.class,
				() -> FlowExecutionTestTool.update(
						collectionName,
						created.getValue("id").toString(),
						updateContent,
						executor
						)
				);
		
		List<FieldValidationError> errors = exception.getFailedResults()
				.stream()
				.flatMap(r -> r.getErrors().stream())
				.toList();
		
		assertThatCollection(errors)
		.isNotEmpty()
		.map(FieldValidationError::getName)
		.contains("array_field.simple_field");
	}
	
	@RepeatedTest(2)
	void shouldAllowArrayUpdatesWhenOnlyItemsAreRestricted(RepetitionInfo info) throws Throwable {
		FullScheme scheme = schemeTestTool.loadScheme("/scheme/property/test-updated.yaml");
		CollectionOperationExecutorMap executor = flowTestTool.executorMap(scheme, contentTestTool);
		
		String collectionName = "lock_updated_in_array_field";
		
		Content created = FlowExecutionTestTool.create(
				collectionName,
				Map.of(
					"array_field",
					List.of(
						Map.of()
						)
					),
				executor);
		
		MapSetterElement mapSetter = new MapSetterElement(
				Map.of("simple_field", new ValueSetterElement<>(null))
				);
		
		SetterUpdateContent setterContent = new SetterUpdateContent();
		setterContent.put(
				"array_field",
				info.getCurrentRepetition() == 1
					? new ArraySetterElement(List.of(mapSetter))
					: new AppendSetterElement(mapSetter)
				);
		
		UpdateContent updateContent = new UpdateContent(setterContent);
		
		assertDoesNotThrow(() -> FlowExecutionTestTool.update(
				collectionName,
				created.getValue("id").toString(),
				updateContent,
				executor
				));
	}
	
	@RepeatedTest(3)
	void shouldNotLockUpdatedOnNormalField(RepetitionInfo info) throws Throwable {
		FullScheme scheme = schemeTestTool.loadScheme("/scheme/property/test-updated.yaml");
		CollectionOperationExecutorMap executor = flowTestTool.executorMap(scheme, contentTestTool);
		
		String collectionName = info.getCurrentRepetition() == 1
				? "lock_updated_with_simple_field"
				: info.getCurrentRepetition() == 2
					? "lock_updated_with_struct_field"
					: "lock_updated_with_array_field";
		
		Content created = FlowExecutionTestTool.create(
				collectionName,
				new HashMap<>(),
				executor);
		
		SetterUpdateContent setterContent = new SetterUpdateContent();
		setterContent.put("normal_field", new ValueSetterElement<>(null));
		
		UpdateContent updateContent = new UpdateContent(setterContent);
		
		assertDoesNotThrow(() -> FlowExecutionTestTool.update(
				collectionName,
				created.getValue("id").toString(),
				updateContent,
				executor
				));
	}
	
}
