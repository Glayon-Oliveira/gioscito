package com.lmlasmo.gioscito.schema.type.support;

import com.lmlasmo.gioscito.core.flow.data.CRUDRepository;
import com.lmlasmo.gioscito.core.flow.data.PsCriteria;
import com.lmlasmo.gioscito.core.flow.data.PsQuery;
import com.lmlasmo.gioscito.core.flow.data.validation.DataValidationResult;
import com.lmlasmo.gioscito.core.flow.data.validation.FieldDataValidationError;
import com.lmlasmo.gioscito.core.flow.data.validation.FieldDataValidator;
import com.lmlasmo.gioscito.core.flow.publisher.ReactiveSingler;
import com.lmlasmo.gioscito.core.flow.publisher.ReactiveSingler.SinglerContextBuilder;

import lombok.NonNull;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
public class CollectionReferenceDataValidator implements FieldDataValidator {
	
	@NonNull private String fieldName;
	@NonNull private String collectionName;
	@NonNull private CRUDRepository repository;

	@Override
	public ReactiveSingler<DataValidationResult> validate(ReactiveSingler<Object> singler) {
		SinglerContextBuilder builder = singler.getBuilder();
		
		return singler.flatMap(obj -> {
			if(obj == null) return builder.build(DataValidationResult.ok());
			
			PsQuery query = PsQuery.of(PsCriteria.where("id").eq(obj.toString()));
			
			return repository.exists(collectionName, query)
					.filter(Boolean::booleanValue)
					.map(e -> DataValidationResult.ok())
					.ifEmpty(builder.build(DataValidationResult.fail(
							new FieldDataValidationError(
									fieldName,
									"Collection with id %s not found".formatted(obj.toString())
									)
							)));
		});
	}
	
}