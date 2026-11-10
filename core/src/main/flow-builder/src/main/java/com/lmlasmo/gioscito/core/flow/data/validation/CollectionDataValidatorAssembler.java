package com.lmlasmo.gioscito.core.flow.data.validation;

import java.util.LinkedHashSet;
import java.util.Set;

import com.lmlasmo.gioscito.core.GioscitoContext;
import com.lmlasmo.gioscito.core.schema.CollectionSchema;
import com.lmlasmo.gioscito.core.schema.FieldSchema;

import lombok.NonNull;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
public class CollectionDataValidatorAssembler {

	@NonNull
	private FieldDataValidatorResolver resolver;
	
	public CollectionDataValidatorAssembler(@NonNull GioscitoContext context) {
		this.resolver = new FieldDataValidatorResolver(context);
	}
	
	public CollectionDataValidator assemble(CollectionSchema collection) {
		Set<FieldDataValidatorComposite> fieldValidators = new LinkedHashSet<>();
		
		for(FieldSchema field: collection.getFields()) {
			fieldValidators.add(resolver.resolve(field));
		}
		
		return new CollectionDataValidator(
				collection.getName(),
				 new FieldDataValidatorCompositeMap(fieldValidators)
				);
	}
	
}
