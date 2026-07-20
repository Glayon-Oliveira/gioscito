package com.lmlasmo.gioscito.schema.property.support;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

import com.lmlasmo.gioscito.core.flow.crud.CRUDOperationType;
import com.lmlasmo.gioscito.core.flow.crud.interceptor.InputInterceptor;
import com.lmlasmo.gioscito.core.flow.crud.interceptor.InputInterceptorFactory;
import com.lmlasmo.gioscito.core.schema.model.CollectionSchema;
import com.lmlasmo.gioscito.core.schema.model.FieldSchema;
import com.lmlasmo.gioscito.core.schema.model.FieldType;
import com.lmlasmo.gioscito.core.schema.ArrayType;
import com.lmlasmo.gioscito.core.schema.StructType;
import com.lmlasmo.gioscito.schema.property.ReadonlyProperty;
import com.lmlasmo.gioscito.schema.property.ReadonlyProperty.OnUpdateOperation;
import com.lmlasmo.gioscito.schema.util.ExtractHelper;

public class ReadonlyInputInterceptorFactory implements InputInterceptorFactory {

	@Override
	public InputInterceptor create(CollectionSchema collection) {
		Map<String, OnUpdateOperation> readonlyFields = extractReadonlyFields(collection.getFields());
		return new ReadonlyInputInterceptor(readonlyFields);
	}

	@Override
	public boolean supports(CollectionSchema collection, CRUDOperationType type) {
		return type == CRUDOperationType.CREATE || type == CRUDOperationType.UPDATE;
	}

	private Map<String, OnUpdateOperation> extractReadonlyFields(Set<FieldSchema> fields) {
		Map<String, OnUpdateOperation> readonlyFields = new HashMap<>();
		
		for(FieldSchema field: fields) {
			Optional<ReadonlyProperty> property = ExtractHelper.extractProperty(field, ReadonlyProperty.class);
			
			if(property.isPresent()) {
				readonlyFields.put(field.getName(), property.get().getOperation());
			}
			
			if(field.getType() instanceof ArrayType arrayType) {
				FieldType subType = arrayType.getSubType();
				
				FieldSchema fakeField = new FieldSchema(
						field.getName()+"[]", 
						subType, 
						field.getProperties(), 
						field.getConstraints());
				
				readonlyFields.putAll(extractReadonlyFields(Set.of(fakeField)));
			}else if(field.getType() instanceof StructType structType) {
				extractReadonlyFields(structType.getStructSchema().getFields())
				.entrySet()
				.stream()
				.map(ey -> {
					return Map.entry(
							String.join(".", field.getName(), ey.getKey()),
							ey.getValue()
							);
				})
				.forEach(ey -> readonlyFields.put(ey.getKey(), ey.getValue()));
			}
		}
		
		return readonlyFields;
	}
	
}