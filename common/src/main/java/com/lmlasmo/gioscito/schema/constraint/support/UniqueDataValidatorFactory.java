package com.lmlasmo.gioscito.schema.constraint.support;

import com.lmlasmo.gioscito.core.flow.FlowBuilderContext;
import com.lmlasmo.gioscito.core.flow.ReactiveSingler.SinglerContextBuilder;
import com.lmlasmo.gioscito.core.flow.WithFlowBuilderContext;
import com.lmlasmo.gioscito.core.flow.content.update.ValueSetterElement;
import com.lmlasmo.gioscito.core.flow.data.CRUDRepository;
import com.lmlasmo.gioscito.core.flow.data.PsCriteria;
import com.lmlasmo.gioscito.core.flow.data.PsQuery;
import com.lmlasmo.gioscito.core.flow.data.validation.DataValidationResult;
import com.lmlasmo.gioscito.core.flow.data.validation.FieldDataValidationError;
import com.lmlasmo.gioscito.core.flow.data.validation.FieldDataValidator;
import com.lmlasmo.gioscito.core.flow.data.validation.FieldDataValidatorFactory;
import com.lmlasmo.gioscito.core.schema.FieldSchema;
import com.lmlasmo.gioscito.schema.constraint.UniqueConstraint;
import com.lmlasmo.gioscito.schema.util.ExtractHelper;

public class UniqueDataValidatorFactory implements FieldDataValidatorFactory, WithFlowBuilderContext {
	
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
		
		String fieldName = fieldSchema.getName();
		String fieldPath = ExtractHelper.extractConstraint(fieldSchema, UniqueConstraint.class)
				.get()
				.getPath();
		
		return singler -> {
			SinglerContextBuilder builder = singler.getBuilder();
			
			return singler.flatMap(c -> {
				Object value = c instanceof ValueSetterElement setter
						? setter.getValue()
						: c;
				
				if(value == null) {
					return builder.build(DataValidationResult.ok());
				}
				
				return builder.context(ctx -> {
					String collectionName = ctx.get("collectionName").toString();
					
					PsQuery query = PsQuery.of(PsCriteria.where(fieldPath).eq(value));
					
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
	public boolean supports(FieldSchema fieldSchema) {
		return ExtractHelper.extractConstraint(fieldSchema, UniqueConstraint.class)
				.isPresent();
	}
	
}