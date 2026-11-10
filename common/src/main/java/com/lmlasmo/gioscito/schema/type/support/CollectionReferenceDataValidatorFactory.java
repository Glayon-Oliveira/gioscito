package com.lmlasmo.gioscito.schema.type.support;

import com.lmlasmo.gioscito.core.flow.FlowBuilderContext;
import com.lmlasmo.gioscito.core.flow.WithFlowBuilderContext;
import com.lmlasmo.gioscito.core.flow.data.CRUDRepository;
import com.lmlasmo.gioscito.core.flow.data.validation.FieldDataValidator;
import com.lmlasmo.gioscito.core.flow.data.validation.FieldDataValidatorFactory;
import com.lmlasmo.gioscito.core.schema.FieldSchema;
import com.lmlasmo.gioscito.schema.type.CollectionReferenceType;

public class CollectionReferenceDataValidatorFactory implements FieldDataValidatorFactory, WithFlowBuilderContext {
	
	private CRUDRepository repository;
	
	@Override
	public void setContext(FlowBuilderContext context) {
		this.repository = context.getRepository();
	}

	@Override
	public FieldDataValidator create(FieldSchema fieldSchema) {
		if(repository == null) {
			throw new IllegalStateException("The context was not provided");
		}
		
		CollectionReferenceType reference = (CollectionReferenceType) fieldSchema.getType();
		
		return new CollectionReferenceDataValidator(fieldSchema.getName(), reference.getCollectionName(), repository); 
	}

	@Override
	public boolean supports(FieldSchema fieldSchema) {
		return fieldSchema.getType() instanceof CollectionReferenceType;
	}
	
}