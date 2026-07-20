package com.lmlasmo.gioscito.scheme.type.support;

import com.lmlasmo.gioscito.core.flow.data.CRUDRepository;
import com.lmlasmo.gioscito.core.flow.data.validation.FieldDataValidator;
import com.lmlasmo.gioscito.core.flow.data.validation.FieldDataValidatorFactory;
import com.lmlasmo.gioscito.core.scheme.model.FieldScheme;
import com.lmlasmo.gioscito.scheme.type.CollectionReferenceType;

import lombok.NonNull;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
public class CollectionReferenceDataValidatorFactory implements FieldDataValidatorFactory {
	
	@NonNull private CRUDRepository repository;

	@Override
	public FieldDataValidator create(FieldScheme fieldScheme) {
		CollectionReferenceType reference = (CollectionReferenceType) fieldScheme.getType();
		
		return new CollectionReferenceDataValidator(fieldScheme.getName(), reference.getCollectionName(), repository); 
	}

	@Override
	public boolean supports(FieldScheme fieldScheme) {
		return fieldScheme.getType() instanceof CollectionReferenceType;
	}
	
}