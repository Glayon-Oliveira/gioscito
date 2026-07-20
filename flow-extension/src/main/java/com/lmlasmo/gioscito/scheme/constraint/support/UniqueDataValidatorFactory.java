package com.lmlasmo.gioscito.scheme.constraint.support;

import com.lmlasmo.gioscito.core.flow.data.CRUDRepository;
import com.lmlasmo.gioscito.core.flow.data.PsCriteria;
import com.lmlasmo.gioscito.core.flow.data.PsQuery;
import com.lmlasmo.gioscito.core.flow.data.validation.DataValidationResult;
import com.lmlasmo.gioscito.core.flow.data.validation.FieldDataValidationError;
import com.lmlasmo.gioscito.core.flow.data.validation.FieldDataValidator;
import com.lmlasmo.gioscito.core.flow.data.validation.FieldDataValidatorFactory;
import com.lmlasmo.gioscito.core.flow.publisher.ReactiveSingler.SinglerContextBuilder;
import com.lmlasmo.gioscito.core.scheme.model.FieldScheme;
import com.lmlasmo.gioscito.scheme.constraint.UniqueConstraint;
import com.lmlasmo.gioscito.scheme.util.ExtractHelper;

import lombok.NonNull;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
public class UniqueDataValidatorFactory implements FieldDataValidatorFactory {
	
	@NonNull private CRUDRepository repository;

	@Override
	public FieldDataValidator create(FieldScheme fieldScheme) {
		String fieldName = fieldScheme.getName();
		String fieldPath = ExtractHelper.extractConstraint(fieldScheme, UniqueConstraint.class)
				.get()
				.getPath();
		
		return singler -> {
			SinglerContextBuilder builder = singler.getBuilder();
			
			return singler.flatMap(c -> {
				return builder.context(ctx -> {
					String collectionName = ctx.get("collectionName").toString();
					
					PsQuery query = PsQuery.of(PsCriteria.where(fieldPath).eq(c));
					
					return repository.exists(collectionName, query)
							.filter(e -> !e)
							.map(e -> DataValidationResult.ok())
							.ifEmpty(builder.build(
									DataValidationResult.fail(new FieldDataValidationError(
											fieldName,
											"The value already in use"
											))
								));
				});
			});
		};
	}

	@Override
	public boolean supports(FieldScheme fieldScheme) {
		return ExtractHelper.extractConstraint(fieldScheme, UniqueConstraint.class)
				.isPresent();
	}
	
}