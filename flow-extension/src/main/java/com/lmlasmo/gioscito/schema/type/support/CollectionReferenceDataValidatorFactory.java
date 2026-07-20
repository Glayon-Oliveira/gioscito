package com.lmlasmo.gioscito.schema.type.support;

import com.lmlasmo.gioscito.core.flow.data.CRUDRepository;
import com.lmlasmo.gioscito.core.flow.data.validation.FieldDataValidator;
import com.lmlasmo.gioscito.core.flow.data.validation.FieldDataValidatorFactory;
import com.lmlasmo.gioscito.core.schema.model.FieldSchema;
import com.lmlasmo.gioscito.schema.type.CollectionReferenceType;

import lombok.NonNull;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
public class CollectionReferenceDataValidatorFactory implements FieldDataValidatorFactory {
	
	@NonNull private CRUDRepository repository;

	@Override
	public FieldDataValidator create(FieldSchema fieldSchema) {
		CollectionReferenceType reference = (CollectionReferenceType) fieldSchema.getType();
		
		return new CollectionReferenceDataValidator(fieldSchema.getName(), reference.getCollectionName(), repository); 
	}

	@Override
	public boolean supports(FieldSchema fieldSchema) {
		return fieldSchema.getType() instanceof CollectionReferenceType;
	}
	
}