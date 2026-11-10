package com.lmlasmo.gioscito.core.flow.content.compiler;

import java.util.LinkedHashSet;
import java.util.Set;

import com.lmlasmo.gioscito.core.GioscitoContext;
import com.lmlasmo.gioscito.core.flow.content.FieldConstraintContentValidator;
import com.lmlasmo.gioscito.core.flow.content.FieldContentValidatorComposite;
import com.lmlasmo.gioscito.core.flow.content.FieldPropertyContentValidator;
import com.lmlasmo.gioscito.core.flow.content.compiler.factory.ConstraintContentValidatorFactory;
import com.lmlasmo.gioscito.core.flow.content.compiler.factory.FieldContentValidatorFactoryRegistry;
import com.lmlasmo.gioscito.core.flow.content.compiler.factory.PropertyContentValidatorFactory;
import com.lmlasmo.gioscito.core.schema.FieldSchema;

import lombok.NonNull;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
public class FieldContentValidatorResolver {

	@NonNull private FieldContentValidatorFactoryRegistry registry;
	
	public FieldContentValidatorResolver(@NonNull GioscitoContext context) {
		this(context.getFieldContentValidatorFactoryRegistry());
	}
		
	public FieldContentValidatorComposite resolve(FieldSchema fieldSchema) {
		String name = fieldSchema.getName();
		Set<FieldPropertyContentValidator> propertyValidators = new LinkedHashSet<>();
		Set<FieldConstraintContentValidator> constraintValidators = new LinkedHashSet<>();
		
		for(PropertyContentValidatorFactory factory: registry.getProperties()) {
			FieldPropertyContentValidator validator = FieldContentDispatcher.dispatch(fieldSchema, factory);
			
			if(validator != null) propertyValidators.add(validator);
		}
		
		for(ConstraintContentValidatorFactory factory: registry.getConstraints()) {
			FieldConstraintContentValidator validator = FieldContentDispatcher.dispatch(fieldSchema, factory);
			
			if(validator != null) constraintValidators.add(validator);
		}
		
		return new FieldContentValidatorComposite(name, propertyValidators, constraintValidators);
	}
	
}
