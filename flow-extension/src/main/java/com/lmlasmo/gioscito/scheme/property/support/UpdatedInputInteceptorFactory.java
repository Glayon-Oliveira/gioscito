package com.lmlasmo.gioscito.scheme.property.support;

import java.util.HashSet;
import java.util.Optional;
import java.util.Set;

import com.lmlasmo.gioscito.core.flow.crud.CRUDOperationType;
import com.lmlasmo.gioscito.core.flow.crud.inteceptor.InputInteceptor;
import com.lmlasmo.gioscito.core.flow.crud.inteceptor.InputInteceptorFactory;
import com.lmlasmo.gioscito.core.scheme.model.CollectionScheme;
import com.lmlasmo.gioscito.core.scheme.model.FieldScheme;
import com.lmlasmo.gioscito.core.scheme.model.impl.ArrayType;
import com.lmlasmo.gioscito.core.scheme.model.impl.StructType;
import com.lmlasmo.gioscito.scheme.property.UpdatedProperty;
import com.lmlasmo.gioscito.scheme.util.ExtractHelper;

public class UpdatedInputInteceptorFactory implements InputInteceptorFactory {

	@Override
	public InputInteceptor create(CollectionScheme collection) {
		Set<String> restrictedFields = extractRestrictedFields(collection.getFields());
		
		return new UpdatedInputInteceptor(restrictedFields);
	}

	@Override
	public boolean supports(CollectionScheme collection, CRUDOperationType type) {
		if(type == CRUDOperationType.UPDATE) {
			return !extractRestrictedFields(collection.getFields()).isEmpty();
		}
		
		return false;
	}
	
	private Set<String> extractRestrictedFields(Set<FieldScheme> fields) {
		Set<String> updatedFields = new HashSet<>();
		
		for(FieldScheme field: fields) {
			Optional<UpdatedProperty> property = ExtractHelper.extractProperty(field, UpdatedProperty.class);
			
			if(property.isPresent() && !property.get().isActive()) {
				updatedFields.add(field.getName());
				continue;
			}
			
			if(field.getType() instanceof ArrayType arrayType) {
				FieldScheme arrayField = new FieldScheme(
						field.getName()+"[]", 
						arrayType.getSubType(), 
						field.getProperties(), 
						field.getConstraints());
				
				updatedFields.addAll(extractRestrictedFields(Set.of(arrayField)));
			}else if(field.getType() instanceof StructType structType) {
				extractRestrictedFields(structType.getStructScheme().getFields())
				.stream()
				.map(f -> String.join(".", field.getName(), f))
				.forEach(updatedFields::add);
			}
		}
		
		return updatedFields;
	}
	
}