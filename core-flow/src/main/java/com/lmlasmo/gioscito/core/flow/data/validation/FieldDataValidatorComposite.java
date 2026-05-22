package com.lmlasmo.gioscito.core.flow.data.validation;

import java.util.Set;

import com.lmlasmo.gioscito.core.flow.publisher.ReactiveSingler;
import com.lmlasmo.gioscito.core.flow.publisher.ReactiveSingler.SinglerContextBuilder;

import lombok.Getter;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
public class FieldDataValidatorComposite {

	@NonNull @Getter private String name;
	@NonNull private Set<FieldDataValidator> validators;
	
	public ReactiveSingler<DataValidationResult> validate(ReactiveSingler<Object> singler) {
		return singler.flatMap(v -> {
			SinglerContextBuilder ctxBuilder = singler.getBuilder();
			
			ReactiveSingler<DataValidationResult> result = ctxBuilder.build(DataValidationResult.ok());
			
			for(FieldDataValidator validator: validators) {
				result = result.flatMap(res -> {
					return validator.validate(ctxBuilder.build(v))							
							.map(res::merge)
							.operation(e -> System.out.println(e.getErrors()));
				})
				.flatMap(res -> {
					if(!res.successful()) {
						return ctxBuilder.error(() -> 
							new DataValidationException(
									"The value of the \"" + name + "\" field failed data validation ",
									res.getErrors()
								)
							);
					}
					
					return ctxBuilder.build(res);
				});
			}
			
			return result;
		});
	}
	
}
