package com.lmlasmo.gioscito.schema.property.support;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;

import com.lmlasmo.gioscito.core.flow.crud.CRUDOperationType;
import com.lmlasmo.gioscito.core.flow.crud.interceptor.InputInterceptor;
import com.lmlasmo.gioscito.core.flow.crud.interceptor.InputInterceptorFactory;
import com.lmlasmo.gioscito.core.schema.model.CollectionSchema;
import com.lmlasmo.gioscito.core.schema.model.FieldSchema;
import com.lmlasmo.gioscito.core.schema.ArrayType;
import com.lmlasmo.gioscito.core.schema.StructType;
import com.lmlasmo.gioscito.schema.property.RequiredProperty;
import com.lmlasmo.gioscito.schema.util.ExtractHelper;

public class RequiredInputInterceptorFactory implements InputInterceptorFactory {

	@Override
	public InputInterceptor create(CollectionSchema collection) {
		List<String> requiredFields = keepLeafPaths(extractNestedFields(collection.getFields()));
		
		return new RequiredInputInterceptor(new ArrayList<>(requiredFields));
	}

	@Override
	public boolean supports(CollectionSchema collection, CRUDOperationType type) {
		boolean operation = type == CRUDOperationType.CREATE || type == CRUDOperationType.UPDATE;
		
		boolean hasRequiredField = !extractNestedFields(collection.getFields()).isEmpty();
		
		return operation && hasRequiredField;
	}
	
	private Set<String> extractNestedFields(Set<FieldSchema> fields) {
		Set<String> requiredFields = new HashSet<>();
		
		for(FieldSchema field: fields) {
			Optional<RequiredProperty> property = ExtractHelper.extractProperty(field, RequiredProperty.class);
			
			if(property.isPresent()) {
				requiredFields.add(field.getName());
			}
			
			if(field.getType() instanceof ArrayType arrayType) {
				FieldSchema fakeField = new FieldSchema(
						field.getName()+"[]", 
						arrayType.getSubType(), 
						field.getProperties(), 
						field.getConstraints());
				
				requiredFields.addAll(extractNestedFields(Set.of(fakeField)));
			}else if(field.getType() instanceof StructType structType) {
				extractNestedFields(structType.getStructSchema().getFields())
				.stream()
				.map(f -> {
					return String.join(".", field.getName(), f);
				})
				.forEach(requiredFields::add);
			}
			
		}
		
		return requiredFields;
	}
	
	private List<String> keepLeafPaths(Set<String> paths) {
	    return paths.stream()
	            .filter(path ->
	                paths.stream()
	                    .filter(other -> !other.equals(path))
	                    .noneMatch(other ->
	                        other.startsWith(path + ".")
	                        || other.startsWith(path + "[].")
	                    )
	            )
	            .toList();
	}
			
}