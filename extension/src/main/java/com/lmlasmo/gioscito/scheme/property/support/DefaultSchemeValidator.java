package com.lmlasmo.gioscito.scheme.property.support;

import java.util.function.UnaryOperator;

import com.lmlasmo.gioscito.core.content.compiler.FieldContentParserResolver;
import com.lmlasmo.gioscito.core.content.compiler.FieldContentValidatorResolver;
import com.lmlasmo.gioscito.core.content.compiler.factory.FieldContentParserFactoryRegistry;
import com.lmlasmo.gioscito.core.content.compiler.factory.FieldContentValidatorFactoryRegistry;
import com.lmlasmo.gioscito.core.content.model.FieldValidationError;
import com.lmlasmo.gioscito.core.content.model.FieldValidationResult;
import com.lmlasmo.gioscito.core.content.model.ParserError;
import com.lmlasmo.gioscito.core.content.model.ParserResult;
import com.lmlasmo.gioscito.core.scheme.compiler.postprocess.ComponentValidationError;
import com.lmlasmo.gioscito.core.scheme.compiler.postprocess.ComponentValidationResult;
import com.lmlasmo.gioscito.core.scheme.compiler.postprocess.FieldSchemeValidator;
import com.lmlasmo.gioscito.core.scheme.model.FieldScheme;
import com.lmlasmo.gioscito.core.scheme.model.FullScheme;
import com.lmlasmo.gioscito.scheme.property.DefaultProperty;
import com.lmlasmo.gioscito.scheme.property.defaultoption.DefaultPropertyOption;
import com.lmlasmo.gioscito.scheme.property.defaultoption.DefaultPropertyOptionValidatorRegistry;
import com.lmlasmo.gioscito.scheme.property.support.DefaultPropertyParser.DefaultOption;

import lombok.NonNull;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
public class DefaultSchemeValidator implements FieldSchemeValidator {

	@NonNull private FieldContentParserFactoryRegistry parseRegistry; 
	@NonNull private FieldContentValidatorFactoryRegistry validatorFactoryRegistry;
	@NonNull private DefaultPropertyOptionValidatorRegistry optionValidatorRegistry;
	
	@Override
	public ComponentValidationResult validate(FullScheme scheme) {
		ComponentValidationResult result = scheme.getCollections()
				.stream()
				.flatMap(c -> c.getFields().stream())
				.map(f -> validate(scheme, f))
				.reduce(ComponentValidationResult.ok(), ComponentValidationResult::merge);
		
		if(result.isFailure()) return result;
		
		result = scheme.getStructs()
				.stream()
				.flatMap(c -> c.getFields().stream())
				.map(f -> validate(scheme, f))
				.reduce(ComponentValidationResult.ok(), ComponentValidationResult::merge);
		
		return result;
	}

	@Override
	public ComponentValidationResult validate(FullScheme scheme, FieldScheme fieldScheme) {
		DefaultProperty defaultProperty = fieldScheme.getProperties()
				.stream()
				.filter(DefaultProperty.class::isInstance)
				.map(DefaultProperty.class::cast)
				.findFirst()
				.orElse(null);
		
		if(defaultProperty == null) return ComponentValidationResult.ok();
		
		DefaultPropertyOption option = defaultProperty.getOption();
		
		if(!(defaultProperty.getOption() instanceof DefaultOption)) {
			ComponentValidationResult result = optionValidatorRegistry.getValidators()
					.stream()
					.map(v -> v.validate(option, fieldScheme.getType()))
					.reduce(ComponentValidationResult.ok(), ComponentValidationResult::merge);
			
			if(result.isFailure()) {
				return result;
			}
		}
		
		UnaryOperator<Object> defaultValue = option.resolveDefault(fieldScheme);
		
		return validateDefaultValue(fieldScheme, defaultValue.apply(null));
	}
	
	private ComponentValidationResult validateDefaultValue(FieldScheme fieldScheme, Object defaultValue) {
		FieldContentParserResolver parserResolver = new FieldContentParserResolver(parseRegistry);
		FieldContentValidatorResolver validatorResolver = new FieldContentValidatorResolver(validatorFactoryRegistry);
		
		ParserResult parserResult = parserResolver.resolve(fieldScheme).parse(defaultValue);
		
		if(!parserResult.isSucessful()) {
			ComponentValidationError error = null;
			
			for(ParserError er: parserResult.getErrors()) {
				error = mountError(er.getField(), er.getMessage(), error);
			}
			
			return ComponentValidationResult.fail(error); 
		}
		
		FieldValidationResult result = validatorResolver.resolve(fieldScheme).validateConstraints(parserResult);
		
		if(result.failure()) {
			ComponentValidationError error = null;
			
			for(FieldValidationError er: result.getErrors()) {
				error = mountError(er.getName(), er.getMessage(), error);
			}
			
			return ComponentValidationResult.fail(error);
		}
		
		return ComponentValidationResult.ok();
	}
	
	private ComponentValidationError mountError(String name, String message, ComponentValidationError error) {
		return error == null 
				? new ComponentValidationError(name, message)
				: new ComponentValidationError(name, message, error);
	}
	
}
