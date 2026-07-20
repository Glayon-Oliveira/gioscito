package com.lmlasmo.gioscito.property;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatCollection;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import org.assertj.core.api.AbstractCollectionAssert;
import org.junit.jupiter.api.RepeatedTest;
import org.junit.jupiter.api.RepetitionInfo;
import org.junit.jupiter.api.TestInstance;
import org.junit.jupiter.api.TestInstance.Lifecycle;

import com.lmlasmo.gioscito.AbstractFlowTest;
import com.lmlasmo.gioscito.core.content.Content;
import com.lmlasmo.gioscito.core.flow.CollectionOperationExecutorMap;
import com.lmlasmo.gioscito.core.flow.crud.update.UpdateContent;
import com.lmlasmo.gioscito.core.scheme.model.CollectionScheme;
import com.lmlasmo.gioscito.core.scheme.model.FullScheme;
import com.lmlasmo.gioscito.scheme.type.StringType;
import com.lmlasmo.gioscito.tool.ContentTestTool;
import com.lmlasmo.gioscito.tool.FlowExecutionTestTool;

@TestInstance(Lifecycle.PER_CLASS)
public class ReadonlyPropertyTest extends AbstractFlowTest {
	
	static final String ANY_VALUE = "ANY VALUE";
	
	@RepeatedTest(3)
	void shouldSetReadonlyFieldToNullAllowingDefaultValueGenerationOnCreate(RepetitionInfo info) throws Throwable {
		FullScheme scheme = schemeTestTool.loadScheme("/scheme/property/test-readonly.yaml");
		CollectionScheme collection = getCollection(scheme, "readonly_fields_with_preserve_mode");
		CollectionOperationExecutorMap executor = flowTestTool.executorMap(scheme, contentTestTool);
		
		Content content = createContent(collection, info.getCurrentRepetition(), executor);
		
		getFromContent(content, null, ANY_VALUE);
		
		assertNotNull(getFromContent(content, "readonly_field"));
		assertNotEquals(ANY_VALUE, getFromContent(content, "readonly_field"));
		
		assertNotNull(getFromContent(content, "struct_field.readonly_field"));
		assertNotEquals(ANY_VALUE, getFromContent(content, "struct_field.readonly_field"));
		
		@SuppressWarnings("unchecked")
		AbstractCollectionAssert<?,?,?,?> collectionAssert = assertThatCollection(getFromContent(content, Collection.class, "array_field"));
		
		if(info.getCurrentRepetition() == 1) {
			collectionAssert.isEmpty();
			return;
		}
		
		collectionAssert.allSatisfy(i -> {
			Map<?,?> itemMap = assertInstanceOf(Map.class, i);
			
			assertNotNull(itemMap.get("readonly_field"));
			assertNotEquals(ANY_VALUE, itemMap.get("readonly_field"));
		});
	}
	
	@RepeatedTest(2)
	void shouldPreserveReadonlyFieldOnSetterUpdate(RepetitionInfo info) throws Throwable {
		FullScheme scheme = schemeTestTool.loadScheme("/scheme/property/test-readonly.yaml");
		CollectionScheme collection = getCollection(scheme, "readonly_fields_with_preserve_mode");
		CollectionOperationExecutorMap executor = flowTestTool.executorMap(scheme, contentTestTool);
		
		Content created = createContent(collection, 2, executor);
		
		Map<String, Object> originalValueMap = Map.of(
				"readonly_field", getFromContent(created, "readonly_field"),
				"struct_field.readonly_field", getFromContent(created, "struct_field.readonly_field")
				);
		
		String newValue = UUID.randomUUID().toString();
		
		UpdateContent updateContent = info.getCurrentRepetition() == 1
				? new UpdateContent()
				: FlowExecutionTestTool.buildSetterUpdate(collection, StringType.class, t -> newValue);
		
		Content updated = FlowExecutionTestTool.update(
				collection.getName(),
				created.getValue("id").toString(),
				updateContent,
				executor);
		
		assertThat(originalValueMap)
		.allSatisfy((k, v) -> {
			Object value = getFromContent(updated, k);
			
			assertNotNull(value);
			assertNotEquals(newValue, value);
			assertEquals(v, value);
		});
	}
	
	@SuppressWarnings("unchecked")
	@RepeatedTest(3)
	void shouldPreserveReadonlyFieldInArrayItemOnSetterUpdate(RepetitionInfo info) throws Throwable {
		FullScheme scheme = schemeTestTool.loadScheme("/scheme/property/test-readonly.yaml");
		CollectionScheme collection = getCollection(scheme, "readonly_fields_with_preserve_mode");
		CollectionOperationExecutorMap executor = flowTestTool.executorMap(scheme, contentTestTool);
		
		Content created = createContentForArrayTest(collection, executor);
		
		Map<String,Object> firstItem = (Map<String,Object>) getFromContent(created, Collection.class, "array_field")
				.toArray()[0];
		
		Object originalValue = firstItem.get("readonly_field");
		
		String newValue = UUID.randomUUID().toString();
		
		UpdateContent updateContent = buildSetterForArrayTest(collection, info.getCurrentRepetition(), newValue);
		
		Content updated = FlowExecutionTestTool.update(
				collection.getName(),
				created.getValue("id").toString(),
				updateContent,
				executor);
		
		assertNotNull(updated.getValue("array_field"));
		
		Object value = ((Map<String,Object>) getFromContent(updated, Collection.class, "array_field")
				.toArray()[info.getCurrentRepetition() == 2 ? 1 : 0])
				.get("readonly_field");
		
		assertNotNull(value);
		assertNotEquals(newValue, value);
		
		if(info.getCurrentRepetition() == 1) {
			assertEquals(originalValue, value);
		}else {
			assertNotEquals(originalValue, value);
		}
	}
	
	@RepeatedTest(5)
	void shouldEnsureReadonlyFieldOnSetterUpdate(RepetitionInfo info) throws Throwable {
		FullScheme scheme = schemeTestTool.loadScheme("/scheme/property/test-readonly.yaml");
		CollectionScheme collection = getCollection(scheme, "readonly_fields_with_ensure_mode");
		CollectionOperationExecutorMap executor = flowTestTool.executorMap(scheme, contentTestTool);
		
		Content created = createContent(collection, 1, executor);
		
		Map<String, Object> originalValueMap = Map.of(
				"readonly_field", getFromContent(created, "readonly_field"),
				"struct_field.readonly_field", getFromContent(created, "struct_field.readonly_field")
				);
		
		String newValue = UUID.randomUUID().toString();
		
		UpdateContent updateContent = info.getCurrentRepetition() == 1
				? new UpdateContent() 
				: FlowExecutionTestTool.buildSetterUpdate(collection, StringType.class, t -> newValue);
		
		if(info.getCurrentRepetition() >= 3) {
			updateContent.getSetter().remove("readonly_field");
			updateContent.getSetter().remove("struct_field.readonly_field");
		}
		
		if(info.getCurrentRepetition() == 4) {
			updateContent.getSetter().remove("normal_field");
		}
		
		if(info.getCurrentRepetition() == 5) {
			updateContent.getSetter().remove("struct_field.normal_field");
		}
		
		Content updated = FlowExecutionTestTool.update(
				collection.getName(),
				created.getValue("id").toString(),
				updateContent,
				executor);
		
		assertThat(originalValueMap)
		.allSatisfy((k, v) -> {
			Object value = getFromContent(updated, k);
			
			assertNotNull(value);
			assertNotEquals(newValue, value);
			
			if(info.getCurrentRepetition() == 1 || (info.getCurrentRepetition() == 5 && k.contains("struct_field"))) {
				assertEquals(v, value);
			}else {
				assertNotEquals(v, value);
			}
		});
	}
	
	@SuppressWarnings("unchecked")
	@RepeatedTest(3)
	void shouldEnsureReadonlyFieldOnSetterUpdateInArrayItem(RepetitionInfo info) throws Throwable {
		FullScheme scheme = schemeTestTool.loadScheme("/scheme/property/test-readonly.yaml");
		CollectionOperationExecutorMap executor = flowTestTool.executorMap(scheme, contentTestTool);
		CollectionScheme collection = getCollection(scheme, "readonly_fields_with_ensure_mode");
		
		Content created = createContentForArrayTest(collection, executor);
		
		Map<String,Object> firstItem = (Map<String,Object>) getFromContent(created, Collection.class, "array_field").toArray()[0];
		
		Object originalValue = firstItem.get("readonly_field");
		
		String newValue = UUID.randomUUID().toString();
		
		UpdateContent updateContent = buildSetterForArrayTest(collection, info.getCurrentRepetition(), newValue);
		
		Content updated = FlowExecutionTestTool.update(
				collection.getName(),
				created.getValue("id").toString(),
				updateContent,
				executor);
		
		assertNotNull(updated.getValue("readonly_field"));
		
		int index = info.getCurrentRepetition() == 2 ? 1 : 0;
		
		assertThat((Map<?,?>) getFromContent(updated, Collection.class, "array_field").toArray()[index])
		.allSatisfy((k, v) -> {
			if(k.equals("normal_field")) return;
			
			assertNotNull(v);
			assertNotEquals(originalValue, v);
			assertNotEquals(newValue, v);
		});
	}
	
	private CollectionScheme getCollection(FullScheme scheme, String name) {
		return scheme.getCollections()
				.stream()
				.filter(c -> c.getName().equals(name))
				.findFirst()
				.get();
	}
	
	private Object getFromContent(Content content, String path) {
		return getFromContent(content.toMap(), path);
	}
	
	private <T> T getFromContent(Content content, Class<T> clazz, String path) {
		return getFromContent(content.toMap(), clazz, path);
	}
	
	@SuppressWarnings("unchecked")
	private <T> T getFromContent(Map<String, Object> content, Class<T> clazz, String path) {
		return (T) getFromContent(content, path);
	}
	
	private Object getFromContent(Map<String, Object> content, String path) {
		String[] parts = path.split("\\.");
		
		Object current = content.get(parts[0]);
		
		for(int cc = 1; cc < parts.length; cc++) {
			Map<?,?> map = (Map<?,?>) current;
			
			current = map.get(parts[cc]);
		}
		
		return current;
	}
	
	private Content createContent(CollectionScheme collection, int option, CollectionOperationExecutorMap executor) throws Throwable {
		Map<String, Object> body = ContentTestTool.buildContent(
				collection,
				StringType.class,
				t -> ANY_VALUE);
		
		switch (option) {
			case 1: {
				body = new HashMap<>();
				break;
			}
			case 2: break;
			case 3: {
				body.put("array_field", List.of(Map.of()));
				break;
			}
			default:
				throw new IllegalArgumentException("Unexpected option: " + option);
		};
		
		return FlowExecutionTestTool.create(
				collection.getName(),
				body,
				executor);
	}
	
	private Content createContentForArrayTest(CollectionScheme collection, CollectionOperationExecutorMap executor) throws Throwable {
		Map<String, Object> body = ContentTestTool.buildContent(
				collection,
				StringType.class,
				t -> ANY_VALUE);
		
		return FlowExecutionTestTool.create(
				collection.getName(),
				body,
				executor);
	}
	
	private UpdateContent buildSetterForArrayTest(CollectionScheme collection, int option, String newValue) {
		return switch (option) {
			case 1: {
				yield FlowExecutionTestTool.buildSetterUpdate(
						collection,
						StringType.class,
						0,
						t -> newValue);
			}
			case 2: {
				yield FlowExecutionTestTool.buildSetterUpdate(
						collection,
						StringType.class,
						true,
						t -> newValue);
			}
			case 3: {
				yield FlowExecutionTestTool.buildSetterUpdate(
						collection,
						StringType.class,
						t -> newValue);
			}
			default:
				throw new IllegalArgumentException("Unexpected option: " + option);
		};
	}
	
}
