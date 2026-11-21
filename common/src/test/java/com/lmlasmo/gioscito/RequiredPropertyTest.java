package com.lmlasmo.gioscito;

import static org.assertj.core.api.Assertions.assertThatCollection;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.RepeatedTest;
import org.junit.jupiter.api.RepetitionInfo;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestInstance;
import org.junit.jupiter.api.TestInstance.Lifecycle;

import com.lmlasmo.gioscito.core.flow.InputInterceptor;
import com.lmlasmo.gioscito.core.flow.content.Content;
import com.lmlasmo.gioscito.core.flow.content.ContentDefinition;
import com.lmlasmo.gioscito.core.flow.content.update.AppendSetterElement;
import com.lmlasmo.gioscito.core.flow.content.update.ArraySetterElement;
import com.lmlasmo.gioscito.core.flow.content.update.IndexSetterElement;
import com.lmlasmo.gioscito.core.flow.content.update.MapSetterElement;
import com.lmlasmo.gioscito.core.flow.content.update.MapUnsetterElement;
import com.lmlasmo.gioscito.core.flow.content.update.SetterElement;
import com.lmlasmo.gioscito.core.flow.content.update.SetterUpdateContent;
import com.lmlasmo.gioscito.core.flow.content.update.UnsetterUpdateContent;
import com.lmlasmo.gioscito.core.flow.content.update.UpdateContent;
import com.lmlasmo.gioscito.core.flow.content.update.ValueSetterElement;
import com.lmlasmo.gioscito.core.flow.content.update.ValueUnsetterElement;
import com.lmlasmo.gioscito.core.schema.CollectionSchema;
import com.lmlasmo.gioscito.core.schema.FullSchema;
import com.lmlasmo.gioscito.core.schema.PipeSchema;
import com.lmlasmo.gioscito.core.schema.PipeStep;
import com.lmlasmo.gioscito.flow.ExecutionMetadata;
import com.lmlasmo.gioscito.flow.SimpleReactiveSingler;
import com.lmlasmo.gioscito.schema.property.support.RequiredInputInterceptorFactory;
import com.lmlasmo.gioscito.tool.ContextTestTool;
import com.lmlasmo.gioscito.tool.SchemaTestTool;
import com.lmlasmo.gioscito.util.ParametizedType;

@TestInstance(Lifecycle.PER_CLASS)
public class RequiredPropertyTest {
	
	FullSchema schema;
	RequiredInputInterceptorFactory factory = new RequiredInputInterceptorFactory();
	
	@BeforeAll
	void setup() throws Throwable  {
		schema = SchemaTestTool.loadSchema("/schema/property/test-required.yaml");
	}

	@AfterEach
	void down() {
		ContextTestTool.clearRepository();
	}

	@Test
	void shouldPopulateSimpleRequiredFieldsInCreate() {
		CollectionSchema collection = findCollection("populate_with_simple_required_field");
		
		assertNotNull(collection);
		assertTrue(factory.supports(collection, (PipeSchema) null));
		assertTrue(factory.supports(collection, (PipeStep) null));
		
		Content content = new Content(new HashMap<>());
		
		InputInterceptor interceptor = factory.create(collection, (PipeSchema) null);
		
		SimpleReactiveSingler<? extends ContentDefinition> singler = new SimpleReactiveSingler<>();
		singler = (SimpleReactiveSingler<? extends ContentDefinition>) interceptor.intecept(singler);
		
		ExecutionMetadata execMetadata = singler.getPipe().apply(ExecutionMetadata.newInstance(content));
		content = execMetadata.getValue(new ParametizedType<Content>());
		
		assertTrue(content.getKeys().contains("field_with_string_type"));
	}
	
	@RepeatedTest(2)
	void shouldPopulateStructWithRequiredFieldsInContent(RepetitionInfo info) {
		CollectionSchema collection = findCollection("populate_struct_with_required_field");
		
		assertNotNull(collection);
		assertTrue(factory.supports(collection, (PipeSchema) null));
		assertTrue(factory.supports(collection, (PipeStep) null));
		
		Map<String, Object> body = new HashMap<>();
		body.put(
			"field_with_struct_type",
			null
			);
		
		Content content = new Content(body);
		
		InputInterceptor interceptor = factory.create(collection, (PipeSchema) null);
		
		SimpleReactiveSingler<? extends ContentDefinition> singler = new SimpleReactiveSingler<>();
		singler = (SimpleReactiveSingler<? extends ContentDefinition>) interceptor.intecept(singler);
		
		ExecutionMetadata execMetadata = singler.getPipe().apply(ExecutionMetadata.newInstance(content));
		content = execMetadata.getValue(new ParametizedType<Content>());
		
		assertNotNull(content.getValue("field_with_struct_type"));
		
		Map<?,?> map = assertInstanceOf(Map.class, content.getValue("field_with_struct_type"));
		
		assertTrue(map.containsKey("field_with_string_type"));
		assertNull(map.get("field_with_string_type"));
	}
	
	@RepeatedTest(2)
	void shouldPopulateArrayWithRequiredFieldsInContent(RepetitionInfo info) {
		CollectionSchema collection = findCollection("populate_array_with_required_field");
		
		assertNotNull(collection);
		assertTrue(factory.supports(collection, (PipeSchema) null));
		assertTrue(factory.supports(collection, (PipeStep) null));
		
		Map<String, Object> body = new HashMap<>();
		body.put(
			"field_with_array_type",
			info.getCurrentRepetition() == 1
				? List.of(Map.of())
				: null
			);
		
		Content content = new Content(body);
		
		InputInterceptor interceptor = factory.create(collection, (PipeSchema) null);
		
		SimpleReactiveSingler<? extends ContentDefinition> singler = new SimpleReactiveSingler<>();
		singler = (SimpleReactiveSingler<? extends ContentDefinition>) interceptor.intecept(singler);
		
		ExecutionMetadata execMetadata = singler.getPipe().apply(ExecutionMetadata.newInstance(content));
		content = execMetadata.getValue(new ParametizedType<Content>());
		
		if(info.getCurrentRepetition() == 2) {
			assertThatCollection((Collection<?>) content.getValue("field_with_array_type"))
			.isNull();
			return;
		}
		
		assertThatCollection((Collection<?>) content.getValue("field_with_array_type"))
			.isNotEmpty()
			.map(Map.class::cast)
			.allMatch(o -> o.containsKey("field_with_string_type"))
			.allSatisfy(o -> assertNull(o.get("field_with_string_type")));
	}
	
	@Test
	void shouldPopulateStructWithRequiredFieldsInSetterUpdate() {
		CollectionSchema collection = findCollection("populate_struct_with_required_field");
		
		assertNotNull(collection);
		assertTrue(factory.supports(collection, (PipeSchema) null));
		assertTrue(factory.supports(collection, (PipeStep) null));

		SetterUpdateContent setterContent = new SetterUpdateContent();
		setterContent.put("field_with_struct_type", new ValueSetterElement<>(null));
		
		UpdateContent update = new UpdateContent(setterContent);
		
		InputInterceptor interceptor = factory.create(collection, (PipeSchema) null);
		
		SimpleReactiveSingler<? extends ContentDefinition> singler = new SimpleReactiveSingler<>();
		singler = (SimpleReactiveSingler<? extends ContentDefinition>) interceptor.intecept(singler);
		
		ExecutionMetadata execMetadata = singler.getPipe().apply(ExecutionMetadata.newInstance(update));
		
		Content content = execMetadata.getValue(new ParametizedType<UpdateContent>())
				.toContent();
		
		Map<?,?> structField = assertInstanceOf(Map.class, content.getValue("field_with_struct_type"));
		
		assertTrue(structField.containsKey("field_with_string_type"));
		assertNull(structField.get("field_with_string_type"));
	}
	
	@RepeatedTest(7)
	void shouldPopulateArrayWithRequiredFieldsInSetterUpdate(RepetitionInfo info) {
		CollectionSchema collection = findCollection("populate_array_with_required_field");
		
		assertNotNull(collection);
		assertTrue(factory.supports(collection, (PipeSchema) null));
		assertTrue(factory.supports(collection, (PipeStep) null));
		
		SetterUpdateContent setterContent = new SetterUpdateContent();
		
		SetterElement element = switch(info.getCurrentRepetition()) {
				case 1 -> new ArraySetterElement(List.of(new ValueSetterElement<>(null)));
				case 2 -> new ArraySetterElement(List.of(new MapSetterElement()));
				case 3 -> new AppendSetterElement(new ValueSetterElement<>(null));
				case 4 -> new AppendSetterElement(new MapSetterElement());
				case 5 -> new IndexSetterElement(0, new ValueSetterElement<>(null));
				case 6 -> new IndexSetterElement(0, new MapSetterElement());
				case 7 -> new ValueSetterElement<>(null);
				default ->
					throw new IllegalArgumentException("Unexpected value: " + info.getCurrentRepetition());
			};
		
		setterContent.put("field_with_array_type", element);
		
		UpdateContent update = new UpdateContent(setterContent);
		
		InputInterceptor interceptor = factory.create(collection, (PipeSchema) null);
		
		SimpleReactiveSingler<? extends ContentDefinition> singler = new SimpleReactiveSingler<>();
		singler = (SimpleReactiveSingler<? extends ContentDefinition>) interceptor.intecept(singler);
		
		ExecutionMetadata execMetadata = singler.getPipe().apply(ExecutionMetadata.newInstance(update));
		
		Content content = execMetadata.getValue(new ParametizedType<UpdateContent>())
				.toContent();
		
		if(info.getCurrentRepetition() == 7) {
			assertNull(content.getValue("field_with_array_type"));
			return;
		}
		
		List<?> arrayValue = new ArrayList<>((Collection<?>) content.getValue("field_with_array_type"));
		
		assertThatCollection(arrayValue).isNotEmpty();
		assertThatCollection(arrayValue).hasSize(1);
		
		for(int cc = 0; cc < arrayValue.size(); cc++) {
			Object item = arrayValue.get(cc);
			
			Map<?,?> map = assertInstanceOf(Map.class, item);
			
			assertTrue(map.containsKey("field_with_string_type"));
			assertNull(map.get("field_with_string_type"));
		}
	}
	
	@Test
	void shouldNotPopulateMissingSimpleRequiredFieldInSetterUpdate() {
		CollectionSchema collection = findCollection("populate_with_simple_required_field");
		
		assertNotNull(collection);
		assertTrue(factory.supports(collection, (PipeSchema) null));
		assertTrue(factory.supports(collection, (PipeStep) null));
	    
		InputInterceptor interceptor = factory.create(collection, (PipeSchema) null);
		
		SimpleReactiveSingler<? extends ContentDefinition> singler = new SimpleReactiveSingler<>();
		singler = (SimpleReactiveSingler<? extends ContentDefinition>) interceptor.intecept(singler);
		
		ExecutionMetadata execMetadata = singler.getPipe().apply(ExecutionMetadata.newInstance(new UpdateContent()));
		
		UpdateContent update = execMetadata.getValue(new ParametizedType<UpdateContent>());
	    
		assertFalse(update.getSetter().containsKey("field_with_string_type"));
	}
	
	@RepeatedTest(2)
	void shouldNotPopulateMissingRequiredFieldWhenStructIsNotReplaced(RepetitionInfo info) {
		CollectionSchema collection = findCollection("populate_struct_with_required_field");
		
		assertNotNull(collection);
		assertTrue(factory.supports(collection, (PipeSchema) null));
		assertTrue(factory.supports(collection, (PipeStep) null));
	    
		SetterUpdateContent setterContent = new SetterUpdateContent();
		setterContent.put("field_with_struct_type", new MapSetterElement());
		
		UpdateContent update = new UpdateContent(setterContent);
		
		InputInterceptor interceptor = factory.create(collection, (PipeSchema) null);
		
		SimpleReactiveSingler<? extends ContentDefinition> singler = new SimpleReactiveSingler<>();
		singler = (SimpleReactiveSingler<? extends ContentDefinition>) interceptor.intecept(singler);
		
		ExecutionMetadata execMetadata = singler.getPipe().apply(ExecutionMetadata.newInstance(update));
		
		update = execMetadata.getValue(new ParametizedType<UpdateContent>());
		
		assertFalse(update.getSetter().containsKey("field_with_string_type"));
	}
	
	@Test
	void shouldNotPopulateProvidedSimpleRequiredFieldInSetterUpdate() {
		CollectionSchema collection = findCollection("populate_with_simple_required_field");
		
		assertNotNull(collection);
		assertTrue(factory.supports(collection, (PipeSchema) null));
		assertTrue(factory.supports(collection, (PipeStep) null));
		
		String value = UUID.randomUUID().toString();
	    
	    SetterUpdateContent setter = new SetterUpdateContent();
	    setter.put("field_with_string_type", new ValueSetterElement<>(value));
	    
	    UpdateContent update = new UpdateContent(setter);
		
		InputInterceptor interceptor = factory.create(collection, (PipeSchema) null);
		
		SimpleReactiveSingler<? extends ContentDefinition> singler = new SimpleReactiveSingler<>();
		singler = (SimpleReactiveSingler<? extends ContentDefinition>) interceptor.intecept(singler);
		
		ExecutionMetadata execMetadata = singler.getPipe().apply(ExecutionMetadata.newInstance(update));
	    
		Content content = execMetadata.getValue(new ParametizedType<UpdateContent>())
				.toContent();
		
		assertTrue(content.getKeys().contains("field_with_string_type"));
		assertNotNull(content.getValue("field_with_string_type"));
		assertEquals(value, content.getValue("field_with_string_type"));
	}
	
	@Test
	void shouldNotPopulateProvidedRequiredFieldWhenStructIsNotReplaced() {
		CollectionSchema collection = findCollection("populate_struct_with_required_field");
		
		assertNotNull(collection);
		assertTrue(factory.supports(collection, (PipeSchema) null));
		assertTrue(factory.supports(collection, (PipeStep) null));
		
		String value = UUID.randomUUID().toString();
	    
		SetterUpdateContent setterContent = new SetterUpdateContent();
		setterContent.put(
				"field_with_struct_type",
				new MapSetterElement(Map.of(
						"field_with_string_type",
						new ValueSetterElement<>(value)
						))
				);
		
	    UpdateContent update = new UpdateContent(setterContent);
		
		InputInterceptor interceptor = factory.create(collection, (PipeSchema) null);
		
		SimpleReactiveSingler<? extends ContentDefinition> singler = new SimpleReactiveSingler<>();
		singler = (SimpleReactiveSingler<? extends ContentDefinition>) interceptor.intecept(singler);
		
		ExecutionMetadata execMetadata = singler.getPipe().apply(ExecutionMetadata.newInstance(update));
	    
		Content content = execMetadata.getValue(new ParametizedType<UpdateContent>())
				.toContent();
		
		Map<?,?> structField = assertInstanceOf(Map.class, content.getValue("field_with_struct_type"));

		assertTrue(structField.containsKey("field_with_string_type"));
		assertNotNull(structField.get("field_with_string_type"));
		assertEquals(value, structField.get("field_with_string_type"));
	}
	
	@RepeatedTest(3)
	void shouldNotPopulateProvidedRequiredArrayItemInSetterUpdate(RepetitionInfo info) {
		CollectionSchema collection = findCollection("populate_array_with_required_field");
		
		assertNotNull(collection);
		assertTrue(factory.supports(collection, (PipeSchema) null));
		assertTrue(factory.supports(collection, (PipeStep) null));
		
		SetterUpdateContent setterContent = new SetterUpdateContent();
		
		String value = UUID.randomUUID().toString();
		
		MapSetterElement mapEl = new MapSetterElement(Map.of(
				"field_with_string_type",
				new ValueSetterElement<>(value)
				));
		
		SetterElement element = switch(info.getCurrentRepetition()) {
				case 1 -> new ArraySetterElement(List.of(mapEl));
				case 2 -> new AppendSetterElement(mapEl);
				case 3 -> new IndexSetterElement(0, mapEl);
				default ->
					throw new IllegalArgumentException("Unexpected value: " + info.getCurrentRepetition());
			};
		
		setterContent.put("field_with_array_type", element);
		
		UpdateContent update = new UpdateContent(setterContent);
		
		InputInterceptor interceptor = factory.create(collection, (PipeSchema) null);
		
		SimpleReactiveSingler<? extends ContentDefinition> singler = new SimpleReactiveSingler<>();
		singler = (SimpleReactiveSingler<? extends ContentDefinition>) interceptor.intecept(singler);
		
		ExecutionMetadata execMetadata = singler.getPipe().apply(ExecutionMetadata.newInstance(update));
	    
		Content content = execMetadata.getValue(new ParametizedType<UpdateContent>())
				.toContent();
		
		List<?> arrayValue = new ArrayList<>((Collection<?>) content.getValue("field_with_array_type"));
		
		assertThatCollection(arrayValue)
		.isNotEmpty()
		.hasSize(1);
		
		for(int cc = 0; cc < arrayValue.size(); cc++) {
			Object item = arrayValue.get(cc);
			
			Map<?,?> map = assertInstanceOf(Map.class, item);
			
			assertTrue(map.containsKey("field_with_string_type"));
			assertNotNull(map.get("field_with_string_type"));
			assertEquals(value, map.get("field_with_string_type"));
		}
	}
	
	@Test
	void  shouldNotUnsetSimpleRequiredField() {
		CollectionSchema collection = findCollection("populate_with_simple_required_field");
		
		assertNotNull(collection);
		assertTrue(factory.supports(collection, (PipeSchema) null));
		assertTrue(factory.supports(collection, (PipeStep) null));
	    
	    UnsetterUpdateContent unsetterContent = new UnsetterUpdateContent();
	    unsetterContent.put(
				"field_with_string_type",
				new ValueUnsetterElement()
				);
	    
	    assertTrue(unsetterContent.containsKey("field_with_string_type"));
	    
	    UpdateContent update = new UpdateContent(unsetterContent);
		
		InputInterceptor interceptor = factory.create(collection, (PipeSchema) null);
		
		SimpleReactiveSingler<? extends ContentDefinition> singler = new SimpleReactiveSingler<>();
		singler = (SimpleReactiveSingler<? extends ContentDefinition>) interceptor.intecept(singler);
		
		ExecutionMetadata execMetadata = singler.getPipe().apply(ExecutionMetadata.newInstance(update));
	    
		update = execMetadata.getValue(new ParametizedType<>());

		assertFalse(update.getUnsetter().containsKey("field_with_string_type"));
	}
	
	@Test
	void shouldNotUnsetRequiredFieldInStruct() {
		CollectionSchema collection = findCollection("populate_struct_with_required_field");
		
		assertNotNull(collection);
		assertTrue(factory.supports(collection, (PipeSchema) null));
		assertTrue(factory.supports(collection, (PipeStep) null));
		
		String path = "field_with_struct_type.field_with_string_type";
	    
		UnsetterUpdateContent unsetterContent = new UnsetterUpdateContent();
	    unsetterContent.put(
				"field_with_struct_type",
				new MapUnsetterElement(
					Map.of(
						"field_with_string_type",
						new ValueUnsetterElement()
					))
				);
	    
	    assertTrue(unsetterContent.containsKey(path));
		
	    UpdateContent update = new UpdateContent(unsetterContent);
		
		InputInterceptor interceptor = factory.create(collection, (PipeSchema) null);
		
		SimpleReactiveSingler<? extends ContentDefinition> singler = new SimpleReactiveSingler<>();
		singler = (SimpleReactiveSingler<? extends ContentDefinition>) interceptor.intecept(singler);
		
		ExecutionMetadata execMetadata = singler.getPipe().apply(ExecutionMetadata.newInstance(update));
	    
		update = execMetadata.getValue(new ParametizedType<>());
		
		assertFalse(update.getUnsetter().containsKey(path));
	}
	
	public CollectionSchema findCollection(String name) {
		return schema.getCollections()
				.stream()
				.filter(c -> c.getName().equals(name))
				.findFirst()
				.orElse(null);
	}
	
}
