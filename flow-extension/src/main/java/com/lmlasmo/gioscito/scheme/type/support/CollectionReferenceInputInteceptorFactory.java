package com.lmlasmo.gioscito.scheme.type.support;

import java.util.Map;
import java.util.stream.Collectors;

import com.lmlasmo.gioscito.core.flow.crud.CRUDOperationType;
import com.lmlasmo.gioscito.core.flow.crud.inteceptor.InputInteceptor;
import com.lmlasmo.gioscito.core.flow.crud.inteceptor.InputInteceptorFactory;
import com.lmlasmo.gioscito.core.flow.data.CRUDRepository;
import com.lmlasmo.gioscito.core.scheme.model.CollectionScheme;
import com.lmlasmo.gioscito.core.scheme.model.FieldScheme;
import com.lmlasmo.gioscito.scheme.type.CollectionReferenceType;

import lombok.NonNull;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
public class CollectionReferenceInputInteceptorFactory implements InputInteceptorFactory {
	
	@NonNull private CRUDRepository repository;

	@Override
	public InputInteceptor create(CollectionScheme collection) {
		Map<String, String> fields = collection.getFields()
				.stream()
				.filter(f -> {
					if(f.getType() instanceof CollectionReferenceType reference) {
						return reference.getCollectionName().equals(collection.getName());
					}
					
					return false;
				})
				.collect(Collectors.toMap(
						FieldScheme::getName, 
						f -> ((CollectionReferenceType) f.getType()).getCollectionName()
						));
		
		return new CollectionReferenceInputInteceptor(repository, fields);
	}

	@Override
	public boolean supports(CollectionScheme collection, CRUDOperationType type) {
		if(type == CRUDOperationType.UPDATE) {
			return collection.getFields()
					.stream()
					.anyMatch(f -> f.getType() instanceof CollectionReferenceType);
		}
		
		return false;
	}
	
}