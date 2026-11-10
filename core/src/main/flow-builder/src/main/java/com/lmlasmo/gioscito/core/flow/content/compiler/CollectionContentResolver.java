package com.lmlasmo.gioscito.core.flow.content.compiler;

import java.util.Map;
import java.util.Map.Entry;
import java.util.Set;
import java.util.stream.Collectors;

import com.lmlasmo.gioscito.core.GioscitoContext;
import com.lmlasmo.gioscito.core.flow.content.AttributeContentTransformer;
import com.lmlasmo.gioscito.core.flow.content.AttributeContentValidator;
import com.lmlasmo.gioscito.core.flow.content.CollectionContentParser;
import com.lmlasmo.gioscito.core.flow.content.CollectionContentProcessor;
import com.lmlasmo.gioscito.core.flow.content.CollectionContentTransformer;
import com.lmlasmo.gioscito.core.flow.content.CollectionContentValidator;
import com.lmlasmo.gioscito.core.flow.content.FieldContentParser;
import com.lmlasmo.gioscito.core.flow.content.FieldContentParserMap;
import com.lmlasmo.gioscito.core.flow.content.FieldContentTransformerComposite;
import com.lmlasmo.gioscito.core.flow.content.FieldContentTransformerCompositeMap;
import com.lmlasmo.gioscito.core.flow.content.FieldContentValidatorComposite;
import com.lmlasmo.gioscito.core.flow.content.FieldContentValidatorCompositeMap;
import com.lmlasmo.gioscito.core.schema.CollectionSchema;

import lombok.NonNull;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
public class CollectionContentResolver {

	@NonNull private FieldContentParserResolver fieldParserResolver;
	@NonNull private FieldContentValidatorResolver fieldValidationResolver;
	@NonNull private FieldContentTransformerResolver fieldTransformerResolver;
	@NonNull private AttributeContentResolver attributeResolver;
	
	public CollectionContentResolver(@NonNull GioscitoContext context) {
		this.fieldParserResolver = new FieldContentParserResolver(context);
		this.fieldValidationResolver = new FieldContentValidatorResolver(context);
		this.fieldTransformerResolver = new FieldContentTransformerResolver(context);
		this.attributeResolver = new AttributeContentResolver(context);
	}
	
	public CollectionContentProcessor resolve(CollectionSchema collectionSchema) {
		String name = collectionSchema.getName();
		
		FieldContentParserMap parserMap = resolveFieldParser(collectionSchema);
		
		FieldContentValidatorCompositeMap fieldValidatorRegistry = resolveFieldValidators(collectionSchema);
		FieldContentTransformerCompositeMap fieldTransformerRegistry = resolveFieldTransformers(collectionSchema);
		
		Set<AttributeContentValidator> attributeValidators = attributeResolver.resolveValidators(collectionSchema);
		Set<AttributeContentTransformer> attributeTransformer = attributeResolver.resolveTransformer(collectionSchema);

		CollectionContentParser collectionParser = new CollectionContentParser(parserMap);
		CollectionContentValidator collectionValidator = new CollectionContentValidator(fieldValidatorRegistry, attributeValidators);
		CollectionContentTransformer collectionTransformer = new CollectionContentTransformer(name, fieldTransformerRegistry, attributeTransformer);
		
		return new CollectionContentProcessor(name, collectionParser, collectionValidator, collectionTransformer);
	}
	
	private FieldContentValidatorCompositeMap resolveFieldValidators(CollectionSchema collectionSchema) {
		Set<FieldContentValidatorComposite> validatorComposites = collectionSchema.getFields()
				.stream()
				.map(f -> fieldValidationResolver.resolve(f))
				.collect(Collectors.toSet());
		
		return new FieldContentValidatorCompositeMap(validatorComposites);
	}
	
	private FieldContentTransformerCompositeMap resolveFieldTransformers(CollectionSchema collectionSchema) {
		Set<FieldContentTransformerComposite> transformerComposites = collectionSchema.getFields()
				.stream()
				.map(f -> fieldTransformerResolver.resolve(f))
				.collect(Collectors.toSet());
		
		return new FieldContentTransformerCompositeMap(transformerComposites);
	}
	
	private FieldContentParserMap resolveFieldParser(CollectionSchema collectionSchema) {
		Map<String, FieldContentParser> parserMap = collectionSchema.getFields()
				.stream()
				.map(f -> Map.entry(f.getName(), fieldParserResolver.resolve(f)))
				.collect(Collectors.toMap(Entry::getKey, Entry::getValue));
		
		return new FieldContentParserMap(parserMap);
	}
	
}