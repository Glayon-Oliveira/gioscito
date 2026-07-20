package com.lmlasmo.gioscito.scheme.property.support;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

import com.lmlasmo.gioscito.core.flow.crud.CRUDOperationType;
import com.lmlasmo.gioscito.core.flow.crud.inteceptor.InputInteceptor;
import com.lmlasmo.gioscito.core.flow.crud.inteceptor.InputInteceptorFactory;
import com.lmlasmo.gioscito.core.scheme.model.CollectionScheme;
import com.lmlasmo.gioscito.core.scheme.model.FieldScheme;
import com.lmlasmo.gioscito.core.scheme.model.FieldType;
import com.lmlasmo.gioscito.core.scheme.model.impl.ArrayType;
import com.lmlasmo.gioscito.core.scheme.model.impl.StructType;
import com.lmlasmo.gioscito.scheme.property.ReadonlyProperty;
import com.lmlasmo.gioscito.scheme.property.ReadonlyProperty.OnUpdateOperation;
import com.lmlasmo.gioscito.scheme.util.ExtractHelper;

public class ReadonlyInputInteceptorFactory implements InputInteceptorFactory {

	@Override
	public InputInteceptor create(CollectionScheme collection) {
		Map<String, OnUpdateOperation> readonlyFields = extractReadonlyFields(collection.getFields());
		return new ReadonlyInputInteceptor(readonlyFields);
	}

	@Override
	public boolean supports(CollectionScheme collection, CRUDOperationType type) {
		return type == CRUDOperationType.CREATE || type == CRUDOperationType.UPDATE;
	}

	private Map<String, OnUpdateOperation> extractReadonlyFields(Set<FieldScheme> fields) {
		Map<String, OnUpdateOperation> readonlyFields = new HashMap<>();
		
		for(FieldScheme field: fields) {
			Optional<ReadonlyProperty> property = ExtractHelper.extractProperty(field, ReadonlyProperty.class);
			
			if(property.isPresent()) {
				readonlyFields.put(field.getName(), property.get().getOperation());
			}
			
			if(field.getType() instanceof ArrayType arrayType) {
				FieldType subType = arrayType.getSubType();
				
				FieldScheme fakeField = new FieldScheme(
						field.getName()+"[]", 
						subType, 
						field.getProperties(), 
						field.getConstraints());
				
				readonlyFields.putAll(extractReadonlyFields(Set.of(fakeField)));
			}else if(field.getType() instanceof StructType structType) {
				extractReadonlyFields(structType.getStructScheme().getFields())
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