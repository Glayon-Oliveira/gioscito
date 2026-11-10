package com.lmlasmo.gioscito.schema.property.support;

import java.util.function.UnaryOperator;

import com.lmlasmo.gioscito.core.GioscitoContext;
import com.lmlasmo.gioscito.core.WithContext;
import com.lmlasmo.gioscito.core.flow.content.FieldValidationError;
import com.lmlasmo.gioscito.core.flow.content.FieldValidationResult;
import com.lmlasmo.gioscito.core.flow.content.ParserError;
import com.lmlasmo.gioscito.core.flow.content.ParserResult;
import com.lmlasmo.gioscito.core.flow.content.compiler.FieldContentParserResolver;
import com.lmlasmo.gioscito.core.flow.content.compiler.FieldContentValidatorResolver;
import com.lmlasmo.gioscito.core.flow.content.compiler.factory.FieldContentParserFactoryRegistry;
import com.lmlasmo.gioscito.core.flow.content.compiler.factory.FieldContentValidatorFactoryRegistry;
import com.lmlasmo.gioscito.core.schema.FieldSchema;
import com.lmlasmo.gioscito.core.schema.FullSchema;
import com.lmlasmo.gioscito.core.schema.compiler.postprocess.ComponentValidationError;
import com.lmlasmo.gioscito.core.schema.compiler.postprocess.ComponentValidationResult;
import com.lmlasmo.gioscito.core.schema.compiler.postprocess.FieldSchemaValidator;
import com.lmlasmo.gioscito.schema.property.DefaultProperty;
import com.lmlasmo.gioscito.schema.property.defaultoption.DefaultPropertyOption;
import com.lmlasmo.gioscito.schema.property.defaultoption.DefaultPropertyOptionValidatorRegistry;
import com.lmlasmo.gioscito.schema.property.support.DefaultPropertyParser.DefaultOption;

import lombok.NonNull;

public class DefaultSchemaValidator implements FieldSchemaValidator, WithContext {

	private FieldContentParserFactoryRegistry parseRegistry; 
	private FieldContentValidatorFactoryRegistry validatorFactoryRegistry;
	private DefaultPropertyOptionValidatorRegistry optionValidatorRegistry;
	
	private boolean usingContext = false;
	
	@Override
	public void setContext(@NonNull GioscitoContext context) {
		this.parseRegistry = context.getFieldContentParserFactoryRegistry();
		this.validatorFactoryRegistry = context.getFieldContentValidatorFactoryRegistry();
		this.optionValidatorRegistry = context.getRequiredEntities()
				.stream()
				.filter(DefaultPropertyOptionValidatorRegistry.class::isInstance)
				.map(DefaultPropertyOptionValidatorRegistry.class::cast)
				.findFirst()
				.orElseThrow(() ->
					new IllegalStateException("Option registry for default property was not provided")
				);
		
		this.usingContext = true;
	}
	
	@Override
	public ComponentValidationResult validate(FullSchema schema) {
		if(!usingContext) {
			throw new IllegalStateException("The context was not provided");
		}
		
		ComponentValidationResult result = schema.getCollections()
				.stream()
				.flatMap(c -> c.getFields().stream())
				.map(f -> validate(schema, f))
				.reduce(ComponentValidationResult.ok(), ComponentValidationResult::merge);
		
		if(result.isFailure()) return result;
		
		result = schema.getStructs()
				.stream()
				.flatMap(c -> c.getFields().stream())
				.map(f -> validate(schema, f))
				.reduce(ComponentValidationResult.ok(), ComponentValidationResult::merge);
		
		return result;
	}

	@Override
	public ComponentValidationResult validate(FullSchema schema, FieldSchema fieldSchema) {
		DefaultProperty defaultProperty = fieldSchema.getProperties()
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
					.map(v -> v.validate(option, fieldSchema.getType()))
					.reduce(ComponentValidationResult.ok(), ComponentValidationResult::merge);
			
			if(result.isFailure()) {
				return result;
			}
		}
		
		UnaryOperator<Object> defaultValue = option.resolveDefault(fieldSchema);
		
		return validateDefaultValue(fieldSchema, defaultValue.apply(null));
	}
	
	private ComponentValidationResult validateDefaultValue(FieldSchema fieldSchema, Object defaultValue) {
		FieldContentParserResolver parserResolver = new FieldContentParserResolver(parseRegistry);
		FieldContentValidatorResolver validatorResolver = new FieldContentValidatorResolver(validatorFactoryRegistry);
		
		ParserResult parserResult = parserResolver.resolve(fieldSchema).parse(defaultValue);
		
		if(!parserResult.isSucessful()) {
			ComponentValidationError error = null;
			
			for(ParserError er: parserResult.getErrors()) {
				error = mountError(er.getField(), er.getMessage(), error);
			}
			
			return ComponentValidationResult.fail(error); 
		}
		
		FieldValidationResult result = validatorResolver.resolve(fieldSchema).validateConstraints(parserResult);
		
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
