package com.lmlasmo.gioscito.core.flow.data.validation;

import java.util.Map.Entry;

import com.lmlasmo.gioscito.core.content.Content;
import com.lmlasmo.gioscito.core.flow.publisher.ReactiveSingler;
import com.lmlasmo.gioscito.core.flow.publisher.ReactiveSingler.SinglerContextBuilder;

import lombok.Getter;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
public class CollectionDataValidator {

	@NonNull @Getter private String collectionName;
	@NonNull private FieldDataValidatorCompositeMap fieldValidatorMap;
	
	public ReactiveSingler<Content> validate(ReactiveSingler<Content> singler) {
		return singler.flatMap(c -> {
			SinglerContextBuilder ctxBuilder = singler.getBuilder();
			
			ReactiveSingler<DataValidationResult> validated = ctxBuilder.build(DataValidationResult.ok());
			
			for(Entry<String, Object> ey: c.toMap().entrySet()) {
				FieldDataValidatorComposite composite = fieldValidatorMap.get(ey.getKey());
				
				if(composite == null) continue;
				
				validated = validated.flatMap(re -> {
					return composite.validate(ctxBuilder.build(ey.getValue()))
							.map(re::merge)
							.ifEmpty(ctxBuilder.build(DataValidationResult.ok()));
				});
			}
			
			return validated.then(ctxBuilder.build(c));
		});
	}
	
}
