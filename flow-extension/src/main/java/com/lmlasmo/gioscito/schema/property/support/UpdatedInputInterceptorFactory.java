package com.lmlasmo.gioscito.schema.property.support;

import java.util.HashSet;
import java.util.Optional;
import java.util.Set;

import com.lmlasmo.gioscito.core.flow.crud.CRUDOperationType;
import com.lmlasmo.gioscito.core.flow.crud.interceptor.InputInterceptor;
import com.lmlasmo.gioscito.core.flow.crud.interceptor.InputInterceptorFactory;
import com.lmlasmo.gioscito.core.schema.model.CollectionSchema;
import com.lmlasmo.gioscito.core.schema.model.FieldSchema;
import com.lmlasmo.gioscito.core.schema.ArrayType;
import com.lmlasmo.gioscito.core.schema.StructType;
import com.lmlasmo.gioscito.schema.property.UpdatedProperty;
import com.lmlasmo.gioscito.schema.util.ExtractHelper;

public class UpdatedInputInterceptorFactory implements InputInterceptorFactory {

	@Override
	public InputInterceptor create(CollectionSchema collection) {
		Set<String> restrictedFields = extractRestrictedFields(collection.getFields());
		
		return new UpdatedInputInterceptor(restrictedFields);
	}

	@Override
	public boolean supports(CollectionSchema collection, CRUDOperationType type) {
		if(type == CRUDOperationType.UPDATE) {
			return !extractRestrictedFields(collection.getFields()).isEmpty();
		}
		
		return false;
	}
	
	private Set<String> extractRestrictedFields(Set<FieldSchema> fields) {
		Set<String> updatedFields = new HashSet<>();
		
		for(FieldSchema field: fields) {
			Optional<UpdatedProperty> property = ExtractHelper.extractProperty(field, UpdatedProperty.class);
			
			if(property.isPresent() && !property.get().isActive()) {
				updatedFields.add(field.getName());
				continue;
			}
			
			if(field.getType() instanceof ArrayType arrayType) {
				FieldSchema arrayField = new FieldSchema(
						field.getName()+"[]", 
						arrayType.getSubType(), 
						field.getProperties(), 
						field.getConstraints());
				
				updatedFields.addAll(extractRestrictedFields(Set.of(arrayField)));
			}else if(field.getType() instanceof StructType structType) {
				extractRestrictedFields(structType.getStructSchema().getFields())
				.stream()
				.map(f -> String.join(".", field.getName(), f))
				.forEach(updatedFields::add);
			}
		}
		
		return updatedFields;
	}
	
}