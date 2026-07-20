package com.lmlasmo.gioscito.property;

import static org.assertj.core.api.Assertions.assertThatCollection;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.Collection;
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
import com.lmlasmo.gioscito.core.flow.CollectionOperationExecutorMap;
import com.lmlasmo.gioscito.core.flow.crud.update.AppendSetterElement;
import com.lmlasmo.gioscito.core.flow.crud.update.ArraySetterElement;
import com.lmlasmo.gioscito.core.flow.crud.update.IndexSetterElement;
import com.lmlasmo.gioscito.core.flow.crud.update.IndexUnsetterElement;
import com.lmlasmo.gioscito.core.flow.crud.update.MapSetterElement;
import com.lmlasmo.gioscito.core.flow.crud.update.MapUnsetterElement;
import com.lmlasmo.gioscito.core.flow.crud.update.SetterElement;
import com.lmlasmo.gioscito.core.flow.crud.update.SetterUpdateContent;
import com.lmlasmo.gioscito.core.flow.crud.update.UnsetterElement;
import com.lmlasmo.gioscito.core.flow.crud.update.UnsetterUpdateContent;
import com.lmlasmo.gioscito.core.flow.crud.update.UpdateContent;
import com.lmlasmo.gioscito.core.flow.crud.update.ValueSetterElement;
import com.lmlasmo.gioscito.core.flow.crud.update.ValueUnsetterElement;
import com.lmlasmo.gioscito.core.scheme.model.FullScheme;
import com.lmlasmo.gioscito.tool.FlowExecutionTestTool;

@TestInstance(Lifecycle.PER_CLASS)
public class RequiredPropertyTest extends AbstractFlowTest {

	@Test
	void shouldPopulateSimpleRequiredFieldsInCreate() throws Throwable {
		FullScheme scheme = schemeTestTool.loadScheme("/scheme/property/test-required.yaml");
		
		CollectionOperationExecutorMap executor = flowTestTool.executorMap(scheme, contentTestTool);
		
		Content created = FlowExecutionTestTool.create(
				"populate_with_simple_required_field",
				new HashMap<>(),
				executor);
		
		
		assertTrue(created.getKeys().contains("field_with_string_type"));
	}
	
	@RepeatedTest(2)
	void shouldPopulateStructWithRequiredFieldsInCreate(RepetitionInfo info) throws Throwable {
		FullScheme scheme = schemeTestTool.loadScheme("/scheme/property/test-required.yaml");
		
		CollectionOperationExecutorMap executor = flowTestTool.executorMap(scheme, contentTestTool);
		
		Map<String, Object> body = new HashMap<>();
		body.put(
			"field_with_struct_type",
			null
			);
		
		Content created = FlowExecutionTestTool.create(
				"populate_struct_with_required_field",
				info.getCurrentRepetition() == 1
					? new HashMap<>()
					: body,
				executor);
		
		
		assertNotNull(created.getValue("field_with_struct_type"));
		
		assertTrue(
				assertInstanceOf(Map.class, created.getValue("field_with_struct_type"))
				.containsKey("field_with_string_type")
				);
	}
	
	@RepeatedTest(2)
	void shouldPopulateArrayWithRequiredFieldsInCreate(RepetitionInfo info) throws Throwable {
		FullScheme scheme = schemeTestTool.loadScheme("/scheme/property/test-required.yaml");
		
		CollectionOperationExecutorMap executor = flowTestTool.executorMap(scheme, contentTestTool);
		
		Map<String, Object> body = new HashMap<>();
		body.put(
			"field_with_array_type",
			info.getCurrentRepetition() == 1
				? List.of(Map.of())
				: null
			);
		
		Content created = FlowExecutionTestTool.create(
				"populate_array_with_required_field",
				body,
				executor);
		
		if(info.getCurrentRepetition() == 2) {
			assertThatCollection((Collection<?>) created.getValue("field_with_array_type"))
			.isEmpty();
			return;
		}
		
		assertThatCollection((Collection<?>) created.getValue("field_with_array_type"))
			.isNotEmpty()
			.allMatch(o -> ((Map<?,?>) o).containsKey("field_with_string_type"));
	}
	
	@Test
	void shouldPopulateStructWithRequiredFieldsInSetterUpdate() throws Throwable {
		FullScheme scheme = schemeTestTool.loadScheme("/scheme/property/test-required.yaml");

		CollectionOperationExecutorMap executor = flowTestTool.executorMap(scheme, contentTestTool);
		
		String collectionName = "populate_struct_with_required_field";
		
		Content created = FlowExecutionTestTool.create(
				collectionName,
				Map.of(
					"field_with_struct_type",
					Map.of(
						"field_with_string_type",
						"Initial value"
						)
					),
				executor);
		
		SetterUpdateContent setterContent = new SetterUpdateContent();
		setterContent.put("field_with_struct_type", new ValueSetterElement<>(null));
		
		UpdateContent updateContent = new UpdateContent(setterContent);
		
		Content updated = FlowExecutionTestTool.update(
				collectionName,
				created.getValue("id").toString(),
				updateContent,
				executor
				);
		
		Map<?,?> structField = assertInstanceOf(Map.class, updated.getValue("field_with_struct_type"));
		
		assertTrue(structField.containsKey("field_with_string_type"));
		assertNull(structField.get("field_with_string_type"));
	}
	
	@RepeatedTest(4)
	void shouldPopulateArrayWithRequiredFieldsInSetterUpdate(RepetitionInfo info) throws Throwable {
		FullScheme scheme = schemeTestTool.loadScheme("/scheme/property/test-required.yaml");

		CollectionOperationExecutorMap executor = flowTestTool.executorMap(scheme, contentTestTool);
		
		String collectionName = "populate_array_with_required_field";
		
		Content created = FlowExecutionTestTool.create(
				collectionName,
				Map.of(
					"field_with_array_type",
					List.of(
						Map.of(
							"field_with_string_type",
							"Initial value"
							)
						)
					),
				executor);
		
		SetterUpdateContent setterContent = new SetterUpdateContent();
		
		SetterElement element = switch(info.getCurrentRepetition()) {
				case 1 -> new ArraySetterElement(List.of(new MapSetterElement()));
				case 2 -> new ValueSetterElement<>(null);
				case 3 -> new AppendSetterElement(new ValueSetterElement<>(null));
				case 4 -> new ArraySetterElement(List.of(new ValueSetterElement<>(null)));
				default ->
					throw new IllegalArgumentException("Unexpected value: " + info.getCurrentRepetition());
			};
		
		setterContent.put("field_with_array_type", element);
		
		Content updated = FlowExecutionTestTool.update(
				collectionName,
				created.getValue("id").toString(),
				new UpdateContent(setterContent),
				executor
				);
		
		List<?> arrayValue = new ArrayList<>((Collection<?>) updated.getValue("field_with_array_type"));
		
		if(info.getCurrentRepetition() == 2) {
			assertThatCollection(arrayValue).isEmpty();
			return;
		}else if(info.getCurrentRepetition() == 3) {
			assertThatCollection(arrayValue).hasSize(2);
		}
		
		for(int cc = 0; cc < arrayValue.size(); cc++) {
			Object item = arrayValue.get(cc);
			
			Map<?,?> map = assertInstanceOf(Map.class, item);
			
			assertTrue(map.containsKey("field_with_string_type"));
			
			if(info.getCurrentRepetition() != 3) {
				assertNull(map.get("field_with_string_type"));
			}else {
				Object value = map.get("field_with_string_type");
				
				if(cc == 0) {
					assertEquals("Initial value", value);
				}else {
					assertNull(value);
				}
			}
		}
	}
	
	@Test
	void shouldNotPopulateMissingSimpleRequiredFieldInSetterUpdate() throws Throwable {
	    FullScheme scheme = schemeTestTool.loadScheme("/scheme/property/test-required.yaml");

	    CollectionOperationExecutorMap executor = flowTestTool.executorMap(scheme, contentTestTool);
	    
	    String collectionName = "populate_with_simple_required_field";
	    
	    Content created = FlowExecutionTestTool.create(
				collectionName,
				Map.of(
					"field_with_string_type",
					"Initial value"
					),
				executor);
	    
	    Object originalValue = created.getValue("field_with_string_type");

		Content updated = FlowExecutionTestTool.update(
				collectionName,
				created.getValue("id").toString(),
				new UpdateContent(),
				executor
				);

		assertTrue(updated.getKeys().contains("field_with_string_type"));
		assertEquals(originalValue, updated.getValue("field_with_string_type"));
	}
	
	@RepeatedTest(2)
	void shouldNotPopulateMissingRequiredFieldWhenStructIsNotReplaced(RepetitionInfo info) throws Throwable {
	    FullScheme scheme = schemeTestTool.loadScheme("/scheme/property/test-required.yaml");

	    CollectionOperationExecutorMap executor = flowTestTool.executorMap(scheme, contentTestTool);
	    
	    String collectionName = "populate_struct_with_required_field";
	    
		Content created = FlowExecutionTestTool.create(
				collectionName,
				Map.of(
					"field_with_struct_type",
					Map.of(
						"field_with_string_type",
						"Initial value"
						)
					),
				executor);
		
		Object originalValue = assertInstanceOf(Map.class, created.getValue("field_with_struct_type"))
	    		.get("field_with_string_type");
		
		SetterUpdateContent setterContent = new SetterUpdateContent();
		setterContent.put("field_with_struct_type", new MapSetterElement());
		
		Content updated = FlowExecutionTestTool.update(
				collectionName,
				created.getValue("id").toString(),
				info.getCurrentRepetition() == 1
					? new UpdateContent()
					: new UpdateContent(setterContent),
				executor
				);
		
		Map<?,?> structField = assertInstanceOf(Map.class, updated.getValue("field_with_struct_type"));

		assertTrue(structField.containsKey("field_with_string_type"));
		assertNotNull(structField.get("field_with_string_type"));
		assertEquals(originalValue, structField.get("field_with_string_type"));
	}
	
	@RepeatedTest(2)
	void shouldNotPopulateMissingRequiredFieldWhenArrayItemIsNotReplaced(RepetitionInfo info) throws Throwable {
	    FullScheme scheme = schemeTestTool.loadScheme("/scheme/property/test-required.yaml");

	    CollectionOperationExecutorMap executor = flowTestTool.executorMap(scheme, contentTestTool);
	    
	    String collectionName = "populate_array_with_required_field";
	    
		Content created = FlowExecutionTestTool.create(
				collectionName,
				Map.of(
					"field_with_array_type",
					List.of(Map.of(
						"field_with_string_type",
						"Initial value"
						))
					),
				executor);
		
		Object originalValue = assertInstanceOf(
				Map.class,
				assertInstanceOf(Collection.class, created.getValue("field_with_array_type"))
					.iterator()
					.next()
				)
	    		.get("field_with_string_type");
		
		SetterUpdateContent setterContent = new SetterUpdateContent();
		setterContent.put(
				"field_with_array_type",
				new IndexSetterElement(
					0,
					new MapSetterElement()
					)
				);
		
		Content updated = FlowExecutionTestTool.update(
				collectionName,
				created.getValue("id").toString(),
				info.getCurrentRepetition() == 1
					? new UpdateContent()
					: new UpdateContent(setterContent),
				executor
				);
		
		Map<?,?> structField = (Map<?, ?>) assertInstanceOf(Collection.class, updated.getValue("field_with_array_type"))
				.iterator()
				.next();

		assertTrue(structField.containsKey("field_with_string_type"));
		assertNotNull(structField.get("field_with_string_type"));
		assertEquals(originalValue, structField.get("field_with_string_type"));
	}
	
	@Test
	void  shouldNotUnsetSimpleRequiredField() throws Throwable {
		FullScheme scheme = schemeTestTool.loadScheme("/scheme/property/test-required.yaml");

	    CollectionOperationExecutorMap executor = flowTestTool.executorMap(scheme, contentTestTool);
	    
	    String collectionName = "populate_with_simple_required_field";
	    
	    Content created = FlowExecutionTestTool.create(
				collectionName,
				Map.of(
					"field_with_string_type",
					"Initial value"
					),
				executor);
	    
	    Object originalValue = created.getValue("field_with_string_type");
	    
	    UnsetterUpdateContent unsetterContent = new UnsetterUpdateContent();
	    unsetterContent.put(
				"field_with_string_type",
				new ValueUnsetterElement()
				);
	    
		Content updated = FlowExecutionTestTool.update(
				collectionName,
				created.getValue("id").toString(),
				new UpdateContent(unsetterContent),
				executor
				);

		assertTrue(updated.getKeys().contains("field_with_string_type"));
		assertNotNull(updated.getValue("field_with_string_type"));
		assertEquals(originalValue, updated.getValue("field_with_string_type"));
	}
	
	@Test
	void shouldNotUnsetRequiredFieldInStruct() throws Throwable {
	    FullScheme scheme = schemeTestTool.loadScheme("/scheme/property/test-required.yaml");

	    CollectionOperationExecutorMap executor = flowTestTool.executorMap(scheme, contentTestTool);
	    
	    String collectionName = "populate_struct_with_required_field";
	    
		Content created = FlowExecutionTestTool.create(
				collectionName,
				Map.of(
					"field_with_struct_type",
					Map.of(
						"field_with_string_type",
						"Initial value"
						)
					),
				executor);
		
		Object originalValue = assertInstanceOf(Map.class, created.getValue("field_with_struct_type"))
	    		.get("field_with_string_type");
		
		UnsetterUpdateContent unsetterContent = new UnsetterUpdateContent();
	    unsetterContent.put(
				"field_with_struct_type",
				new MapUnsetterElement(
					Map.of(
						"field_with_string_type",
						new ValueUnsetterElement()
					))
				);
		
		Content updated = FlowExecutionTestTool.update(
				collectionName,
				created.getValue("id").toString(),
				new UpdateContent(unsetterContent),
				executor
				);
		
		Map<?,?> structField = assertInstanceOf(Map.class, updated.getValue("field_with_struct_type"));

		assertTrue(structField.containsKey("field_with_string_type"));
		assertNotNull(structField.get("field_with_string_type"));
		assertEquals(originalValue, structField.get("field_with_string_type"));
	}
	
	@RepeatedTest(2)
	void shouldNotUnsetRequiredFieldInArrayItem(RepetitionInfo info) throws Throwable {
	    FullScheme scheme = schemeTestTool.loadScheme("/scheme/property/test-required.yaml");

	    CollectionOperationExecutorMap executor = flowTestTool.executorMap(scheme, contentTestTool);
	    
	    String collectionName = "populate_array_with_required_field";
	    
		Content created = FlowExecutionTestTool.create(
				collectionName,
				Map.of(
					"field_with_array_type",
					List.of(Map.of(
						"field_with_string_type",
						"Initial value"
						))
					),
				executor);
		
		Object originalValue = assertInstanceOf(
				Map.class,
				assertInstanceOf(Collection.class, created.getValue("field_with_array_type"))
					.iterator()
					.next()
				)
	    		.get("field_with_string_type");
		
		UnsetterUpdateContent unsetterContent = new UnsetterUpdateContent();
		UnsetterElement element = null;
		
		if(info.getCurrentRepetition() == 1) {
			element = new IndexUnsetterElement(0,
					new MapUnsetterElement(
						Map.of(
							"field_with_string_type",
							new ValueUnsetterElement()
							)
						)
					);
		}else if(info.getCurrentRepetition() == 2) {
			element = new IndexUnsetterElement(0, new ValueUnsetterElement());
		}
		
		unsetterContent.put("field_with_array_type", element);
		
		Content updated = FlowExecutionTestTool.update(
				collectionName,
				created.getValue("id").toString(),
				new UpdateContent(unsetterContent),
				executor
				);
		
		if(info.getCurrentRepetition() == 2) {
			assertThatCollection((Collection<?>) updated.getValue("field_with_array_type"))
			.isEmpty();
			return;
		}
		
		Map<?,?> structField = (Map<?, ?>) assertInstanceOf(Collection.class, updated.getValue("field_with_array_type"))
				.iterator()
				.next();

		assertTrue(structField.containsKey("field_with_string_type"));
		assertNotNull(structField.get("field_with_string_type"));
		assertEquals(originalValue, structField.get("field_with_string_type"));
	}
	
}
