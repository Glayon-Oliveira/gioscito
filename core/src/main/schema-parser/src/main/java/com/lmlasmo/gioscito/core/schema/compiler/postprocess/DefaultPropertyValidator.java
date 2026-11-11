package com.lmlasmo.gioscito.core.schema.compiler.postprocess;

import java.util.function.UnaryOperator;

import com.lmlasmo.gioscito.core.GioscitoContext;
import com.lmlasmo.gioscito.core.flow.content.FieldValidationError;
import com.lmlasmo.gioscito.core.flow.content.FieldValidationResult;
import com.lmlasmo.gioscito.core.flow.content.ParserError;
import com.lmlasmo.gioscito.core.flow.content.ParserResult;
import com.lmlasmo.gioscito.core.flow.content.compiler.FieldContentParserResolver;
import com.lmlasmo.gioscito.core.flow.content.compiler.FieldContentValidatorResolver;
import com.lmlasmo.gioscito.core.flow.content.compiler.factory.FieldContentParserFactoryRegistry;
import com.lmlasmo.gioscito.core.flow.content.compiler.factory.FieldContentValidatorFactoryRegistry;
import com.lmlasmo.gioscito.core.schema.DefaultProperty;
import com.lmlasmo.gioscito.core.schema.DefaultPropertyOption;
import com.lmlasmo.gioscito.core.schema.FieldSchema;
import com.lmlasmo.gioscito.core.schema.FullSchema;
import com.lmlasmo.gioscito.core.schema.compiler.parser.DefaultPropertyParser.DefaultOption;

import lombok.NonNull;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
public class DefaultPropertyValidator implements FieldSchemaValidator {

	@NonNull private FieldContentParserFactoryRegistry parseRegistry; 
	@NonNull private FieldContentValidatorFactoryRegistry validatorFactoryRegistry;
	@NonNull private DefaultPropertyOptionValidatorRegistry optionValidatorRegistry;
	
	public DefaultPropertyValidator(@NonNull GioscitoContext context) {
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
	}
	
	@Override
	public ComponentValidationResult validate(FullSchema schema) {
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
