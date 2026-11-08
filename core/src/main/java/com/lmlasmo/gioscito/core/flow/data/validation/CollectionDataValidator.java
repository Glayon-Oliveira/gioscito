package com.lmlasmo.gioscito.core.flow.data.validation;

import java.util.Map.Entry;

import com.lmlasmo.gioscito.core.flow.ReactiveSingler;
import com.lmlasmo.gioscito.core.flow.ReactiveSingler.SinglerContextBuilder;
import com.lmlasmo.gioscito.core.flow.content.Content;
import com.lmlasmo.gioscito.core.flow.content.ContentDefinition;
import com.lmlasmo.gioscito.core.flow.content.update.SetterElement;
import com.lmlasmo.gioscito.core.flow.content.update.SetterUpdateContent;
import com.lmlasmo.gioscito.core.flow.content.update.UpdateContent;

import lombok.Getter;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
public class CollectionDataValidator {

	@NonNull @Getter private String collectionName;
	@NonNull private FieldDataValidatorCompositeMap fieldValidatorMap;
	
	public <T extends ContentDefinition> ReactiveSingler<T> validate(ReactiveSingler<T> singler) {
		return singler.flatMap(cd -> {
			SinglerContextBuilder ctxBuilder = singler.getBuilder();
			
			if(cd instanceof Content content) {
				return validate(content, ctxBuilder)
						.then(ctxBuilder.build(cd));
			}else if(cd instanceof UpdateContent content) {
				return validate(content, ctxBuilder)
						.then(ctxBuilder.build(cd));
			}
			
			return ctxBuilder.build(cd);
		});
	}
	
	private ReactiveSingler<DataValidationResult> validate(Content content, SinglerContextBuilder builder) {
		ReactiveSingler<DataValidationResult> validated = builder.build(DataValidationResult.ok());
		
		for(Entry<String, Object> ey: content.toMap().entrySet()) {
			FieldDataValidatorComposite composite = fieldValidatorMap.get(ey.getKey());
			
			if(composite == null) continue;
			
			validated = validated.flatMap(re -> {
				return composite.validate(builder.build(ey.getValue()))
						.map(re::merge)
						.ifEmpty(builder.build(DataValidationResult.ok()));
			});
		}
		
		return validated;
	}
	
	private ReactiveSingler<DataValidationResult> validate(UpdateContent content, SinglerContextBuilder builder) {
		ReactiveSingler<DataValidationResult> validated = builder.build(DataValidationResult.ok());
		SetterUpdateContent setter = content.getSetter();
		
		for(Entry<String, SetterElement> ey: setter.entrySet()) {
			FieldDataValidatorComposite composite = fieldValidatorMap.get(ey.getKey());
			
			if(composite == null) continue;
			
			validated = validated.flatMap(re -> {
				return composite.validate(builder.build(ey.getValue()))
						.map(re::merge)
						.ifEmpty(builder.build(DataValidationResult.ok()));
			});
		}
		
		return validated;
	}
	
}
