package com.lmlasmo.gioscito.scheme.property.support;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;

import com.lmlasmo.gioscito.core.flow.crud.CRUDOperationType;
import com.lmlasmo.gioscito.core.flow.crud.inteceptor.InputInteceptor;
import com.lmlasmo.gioscito.core.flow.crud.inteceptor.InputInteceptorFactory;
import com.lmlasmo.gioscito.core.scheme.model.CollectionScheme;
import com.lmlasmo.gioscito.core.scheme.model.FieldScheme;
import com.lmlasmo.gioscito.core.scheme.model.impl.ArrayType;
import com.lmlasmo.gioscito.core.scheme.model.impl.StructType;
import com.lmlasmo.gioscito.scheme.property.RequiredProperty;
import com.lmlasmo.gioscito.scheme.util.ExtractHelper;

public class RequiredInputInteceptorFactory implements InputInteceptorFactory {

	@Override
	public InputInteceptor create(CollectionScheme collection) {
		List<String> requiredFields = keepLeafPaths(extractInnerFields(collection.getFields()));
		
		return new RequiredInputInteceptor(new ArrayList<>(requiredFields));
	}

	@Override
	public boolean supports(CollectionScheme collection, CRUDOperationType type) {
		boolean operation = type == CRUDOperationType.CREATE || type == CRUDOperationType.UPDATE;
		
		boolean hasRequiredField = !extractInnerFields(collection.getFields()).isEmpty();
		
		return operation && hasRequiredField;
	}
	
	private Set<String> extractInnerFields(Set<FieldScheme> fields) {
		Set<String> requiredFields = new HashSet<>();
		
		for(FieldScheme field: fields) {
			Optional<RequiredProperty> property = ExtractHelper.extractProperty(field, RequiredProperty.class);
			
			if(property.isPresent()) {
				requiredFields.add(field.getName());
			}
			
			if(field.getType() instanceof ArrayType arrayType) {
				FieldScheme fakeField = new FieldScheme(
						field.getName()+"[]", 
						arrayType.getSubType(), 
						field.getProperties(), 
						field.getConstraints());
				
				requiredFields.addAll(extractInnerFields(Set.of(fakeField)));
			}else if(field.getType() instanceof StructType structType) {
				extractInnerFields(structType.getStructScheme().getFields())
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