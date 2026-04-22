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
	
	public ReactiveSingler<Void> validate(ReactiveSingler<Object> singler) {
		return singler.flatMap(v -> {
			SinglerContextBuilder ctxBuilder = singler.getBuilder();
			
			ReactiveSingler<?> validated = ctxBuilder.build(v);
					
			for(FieldDataValidator validator: validators) {
				validated = singler.as(validator::validate)
						.then(ctxBuilder.build(v));
			}
			
			return validated.then(ctxBuilder.empty());
		});
	}
	
}
