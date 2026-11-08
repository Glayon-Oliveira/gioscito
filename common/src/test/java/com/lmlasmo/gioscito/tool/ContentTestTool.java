package com.lmlasmo.gioscito.tool;

import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.ServiceLoader;
import java.util.Set;
import java.util.function.Function;

import com.lmlasmo.gioscito.core.flow.content.compiler.CollectionContentProcessorGenerator;
import com.lmlasmo.gioscito.core.flow.content.compiler.CollectionContentProcessorGeneratorBuilder;
import com.lmlasmo.gioscito.core.flow.content.compiler.factory.AttributeContentFactoryRegistry;
import com.lmlasmo.gioscito.core.flow.content.compiler.factory.FieldContentParserFactoryRegistry;
import com.lmlasmo.gioscito.core.flow.content.compiler.factory.FieldContentTransformerFactoryRegistry;
import com.lmlasmo.gioscito.core.flow.content.compiler.factory.FieldContentValidatorFactoryRegistry;
import com.lmlasmo.gioscito.core.flow.content.compiler.registration.AttributeContentRegistration;
import com.lmlasmo.gioscito.core.flow.content.compiler.registration.FieldContentParserRegistration;
import com.lmlasmo.gioscito.core.flow.content.compiler.registration.FieldContentTransformerRegistration;
import com.lmlasmo.gioscito.core.flow.content.compiler.registration.FieldContentValidatorRegistration;
import com.lmlasmo.gioscito.core.flow.data.CRUDRepository;
import com.lmlasmo.gioscito.core.schema.ArrayType;
import com.lmlasmo.gioscito.core.schema.CollectionSchema;
import com.lmlasmo.gioscito.core.schema.FieldSchema;
import com.lmlasmo.gioscito.core.schema.FieldType;
import com.lmlasmo.gioscito.core.schema.StructType;
import com.lmlasmo.gioscito.core.util.AbstractRegistration;
import com.lmlasmo.gioscito.core.util.Registration;
import com.lmlasmo.gioscito.flow.data.InMemoryCRUDRepository;

import lombok.Getter;

@Getter
public final class ContentTestTool {
	
	private CRUDRepository repository = new InMemoryCRUDRepository();
	
	private FieldContentParserFactoryRegistry parserRegistry = FieldContentParserFactoryRegistry.open();
	private FieldContentValidatorFactoryRegistry validatorRegistry = FieldContentValidatorFactoryRegistry.open();
	private FieldContentTransformerFactoryRegistry transformerRegistry = FieldContentTransformerFactoryRegistry.open();
	private AttributeContentFactoryRegistry attributeRegistry = AttributeContentFactoryRegistry.open();
	
	private boolean registed = false;

	public static Set<FieldContentParserRegistration> register(FieldContentParserFactoryRegistry registry, CRUDRepository repository) {
		ServiceLoader<FieldContentParserRegistration> loader = ServiceLoader.load(FieldContentParserRegistration.class);
		
		Set<FieldContentParserRegistration> registrations = new LinkedHashSet<>();
		loader.forEach(registrations::add);
		
		registrations
		.forEach(r -> {
			if(r instanceof AbstractRegistration re && (!re.getDenyNull().isEmpty() && !re.getDenyNull().contains(CRUDRepository.class))) {
				return;
			}
		
			r.add(registry);
			
			if(r.requires().contains(CRUDRepository.class)) {
				r.add(repository);
			}
		});
		
		return registrations;
	}
	
	public static Set<FieldContentValidatorRegistration> register(FieldContentValidatorFactoryRegistry registry, CRUDRepository repository) {
		ServiceLoader<FieldContentValidatorRegistration> loader = ServiceLoader.load(FieldContentValidatorRegistration.class);
		
		Set<FieldContentValidatorRegistration> registrations = new LinkedHashSet<>();
		loader.forEach(registrations::add);
		
		registrations
		.forEach(r -> {
			if(r instanceof AbstractRegistration re && (!re.getDenyNull().isEmpty() && !re.getDenyNull().contains(CRUDRepository.class))) {
				return;
			}
		
			r.add(registry);
			
			if(r.requires().contains(CRUDRepository.class)) {
				r.add(repository);
			}
		});
		
		return registrations;
	}
	
	public static Set<FieldContentTransformerRegistration> register(FieldContentTransformerFactoryRegistry registry, CRUDRepository repository) {
		ServiceLoader<FieldContentTransformerRegistration> loader = ServiceLoader.load(FieldContentTransformerRegistration.class);
		
		Set<FieldContentTransformerRegistration> registrations = new LinkedHashSet<>();
		loader.forEach(registrations::add);
		
		registrations
		.forEach(r -> {
			if(r instanceof AbstractRegistration re && (!re.getDenyNull().isEmpty() && !re.getDenyNull().contains(CRUDRepository.class))) {
				return;
			}
		
			r.add(registry);
			
			if(r.requires().contains(CRUDRepository.class)) {
				r.add(repository);
			}
		});
		
		return registrations;
	}
	
	public Set<AttributeContentRegistration> register(AttributeContentFactoryRegistry registry, CRUDRepository repository) {
		ServiceLoader<AttributeContentRegistration> loader = ServiceLoader.load(AttributeContentRegistration.class);
		
		Set<AttributeContentRegistration> registrations = new LinkedHashSet<>();
		loader.forEach(registrations::add);
		
		registrations
		.forEach(r -> {
			if(r instanceof AbstractRegistration re && (!re.getDenyNull().isEmpty() && !re.getDenyNull().contains(CRUDRepository.class))) {
				return;
			}
		
			r.add(registry);
			
			if(r.requires().contains(CRUDRepository.class)) {
				r.add(repository);
			}
		});
		
		return registrations;
	}
	
	public void register() {
		if(!registed) {
			register(parserRegistry, repository).forEach(Registration::register);
			register(validatorRegistry, repository).forEach(Registration::register);
			register(transformerRegistry, repository).forEach(Registration::register);
			register(attributeRegistry, repository).forEach(Registration::register);
			
			registed = true;
		}
	}
	
	public CollectionContentProcessorGenerator generator() {
		register();
		
		return CollectionContentProcessorGeneratorBuilder.newInstance()
				.with(parserRegistry)
				.with(validatorRegistry)
				.with(transformerRegistry)
				.with(attributeRegistry)
				.build();
	}
	
	public static Map<String, Object> buildContent(CollectionSchema collection, Class<? extends FieldType> targetType,
			Function<FieldSchema, Object> valueProvider) {

		Map<String, Object> content = new HashMap<>();

		for (FieldSchema field : collection.getFields()) {
			Object value = resolveValue(field, field.getType(), targetType, valueProvider);
			
			if(valueProvider.apply(field) != null && value == null) {
				continue;
			}
			
			content.put(field.getName(), value);
		}

		return content;
	}
	
	private static Object resolveValue(FieldSchema field, FieldType currentType, Class<? extends FieldType> targetType,
			Function<FieldSchema, Object> valueProvider) {

		if (targetType.isInstance(currentType)) {
			return valueProvider.apply(field);
		}

		if (currentType instanceof ArrayType arrayType) {
			Object subValue = resolveValue(field, arrayType.getSubType(), targetType, valueProvider);

			if (subValue != null) {
				return List.of(subValue);
			}
			
			return null;
		}

		if (currentType instanceof StructType structType) {
			Map<String, Object> struct = new HashMap<>();

			for (FieldSchema subField : structType.getStructSchema().getFields()) {
				Object subValue = resolveValue(subField, subField.getType(), targetType, valueProvider);

				if (subValue != null) {
					struct.put(subField.getName(), subValue);
				}
			}

			return struct.isEmpty() ? Map.of() : struct;
		}
		
		return null;
	}
	
}
