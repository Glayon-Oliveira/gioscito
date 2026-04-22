package com.lmlasmo.gioscito.core.flow.data.validation;

import java.util.LinkedHashSet;
import java.util.Set;

import com.lmlasmo.gioscito.core.scheme.model.CollectionScheme;
import com.lmlasmo.gioscito.core.scheme.model.FieldScheme;

import lombok.NonNull;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
public class CollectionDataValidatorAssembler {

	@NonNull
	private FieldDataValidatorResolver resolver;
	
	public CollectionDataValidator assemble(CollectionScheme collection) {
		Set<FieldDataValidatorComposite> fieldValidators = new LinkedHashSet<>();
		
		for(FieldScheme field: collection.getFields()) {
			fieldValidators.add(resolver.resolve(field));
		}
		
		return new CollectionDataValidator(
				collection.getName(),
				 new FieldDataValidatorCompositeMap(fieldValidators)
				);
	}
	
}
