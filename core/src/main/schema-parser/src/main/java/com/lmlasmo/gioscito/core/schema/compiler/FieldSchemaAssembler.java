package com.lmlasmo.gioscito.core.schema.compiler;

import java.util.LinkedHashSet;
import java.util.Map;
import java.util.Set;

import com.lmlasmo.gioscito.core.GioscitoContext;
import com.lmlasmo.gioscito.core.schema.FieldConstraint;
import com.lmlasmo.gioscito.core.schema.FieldProperty;
import com.lmlasmo.gioscito.core.schema.FieldType;
import com.lmlasmo.gioscito.core.schema.compiler.parser.DefaultPropertyParser;
import com.lmlasmo.gioscito.core.schema.compiler.parser.FieldConstraintParserResult;
import com.lmlasmo.gioscito.core.schema.compiler.parser.FieldPropertyParserResult;
import com.lmlasmo.gioscito.core.schema.compiler.parser.FieldSchemaParserResult;
import com.lmlasmo.gioscito.core.schema.compiler.parser.FieldTypeParserResult;

import lombok.NonNull;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
public class FieldSchemaAssembler {

	@NonNull private FieldTypeResolver typeResolver;
	@NonNull private FieldPropertyResolver propertyResolver;
	@NonNull private FieldConstraintResolver constraintResolver;
	
	public FieldSchemaAssembler(@NonNull GioscitoContext context) {
		this(
			new FieldTypeResolver(context.getFieldParserRegistry()),
			new FieldPropertyResolver(context.getFieldParserRegistry(), new DefaultPropertyParser(context)),
			new FieldConstraintResolver(context.getFieldParserRegistry())
		);
	}
	
	public FieldSchemaParserResult assemble(@NonNull String name, @NonNull Object value) {
		if(!name.matches(FullSchemaAssembler.COMPONENT_NAMING_REGEX)) {
			throw new RuntimeException("Field name must contain at least one letter and only letters, numbers, '_' and '-' are allowed");
		}
		
		FieldTypeParserResult<?> type = null;
		Set<FieldPropertyParserResult<?>> properties = new LinkedHashSet<>();
		Set<FieldConstraintParserResult<?>> constraints = new LinkedHashSet<>();
		
		try {
			if(value instanceof Map<?,?> fieldMap) {
				type = resolveType(fieldMap);
				
				constraints.addAll(resolveConstraints(type, fieldMap));
				properties.addAll(resolveProperties(type, fieldMap));
			}else if(value instanceof String) {
				type = resolveType(value.toString());
			}else {
				Class<?> clazz = value.getClass();
				throw new IllegalArgumentException("Value %s.%s not supported. Field must be string (type) or map".formatted(clazz.getPackageName(), clazz.getName()));
			}
		}catch(Exception e) {
			throw new RuntimeException("The field '" + name + "' cannot be resolved", e);
		}
		
		return new FieldSchemaParserResult(name, type, properties, constraints);
	}
	
	private FieldTypeParserResult<? extends FieldType> resolveType(String value) {
		return typeResolver.resolve(value);
	}
	
	private FieldTypeParserResult<? extends FieldType> resolveType(Map<?, ?> fieldMap) {
		Object type = fieldMap.remove("type");
		
		return typeResolver.resolve(type);
	}
	
	private Set<FieldConstraintParserResult<? extends FieldConstraint>> resolveConstraints(FieldTypeParserResult<?> type, Map<?, ?> fieldMap) {
		if(type.isFailure()) return Set.of();
		
		Set<FieldConstraintParserResult<?>> constraintsSet = new LinkedHashSet<>();
		
		Object constraints = fieldMap.remove("constraints");
		
		if(constraints == null) return constraintsSet;
		
		if(constraints instanceof Map<?,?> constraintMap) {
			constraintMap.forEach((k, v)-> {
				FieldConstraintParserResult<?> constraint = constraintResolver.resolve(type.getValue(), k.toString(), v);
				
				constraintsSet.add(constraint);
			});
		}else {
			Class<?> clazz = constraints.getClass();
			throw new RuntimeException("Object %s.%s not supported".formatted(clazz.getPackageName(), clazz.getName()));
		}
		
		return constraintsSet;
	}
	
	private Set<FieldPropertyParserResult<? extends FieldProperty>> resolveProperties(FieldTypeParserResult<?> type, Map<?,?> fieldMap) {
		if(type.isFailure()) return Set.of();
		
		Set<FieldPropertyParserResult<?>> properties = new LinkedHashSet<>();
		
		fieldMap.forEach((k, v) -> {
			FieldPropertyParserResult<?> property = propertyResolver.resolve(type.getValue(), k.toString(), v);
			
			properties.add(property);
		});
		
		return properties;
	}
	
}
