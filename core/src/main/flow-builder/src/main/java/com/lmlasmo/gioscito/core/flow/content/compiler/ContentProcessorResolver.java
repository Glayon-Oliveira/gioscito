package com.lmlasmo.gioscito.core.flow.content.compiler;

import java.util.LinkedHashSet;
import java.util.Map;
import java.util.Map.Entry;
import java.util.Set;
import java.util.stream.Collectors;

import com.lmlasmo.gioscito.core.GioscitoContext;
import com.lmlasmo.gioscito.core.flow.content.AttributeContentTransformer;
import com.lmlasmo.gioscito.core.flow.content.AttributeContentValidator;
import com.lmlasmo.gioscito.core.flow.content.ContentParser;
import com.lmlasmo.gioscito.core.flow.content.ContentProcessor;
import com.lmlasmo.gioscito.core.flow.content.ContentTransformer;
import com.lmlasmo.gioscito.core.flow.content.ContentValidator;
import com.lmlasmo.gioscito.core.flow.content.FieldContentParser;
import com.lmlasmo.gioscito.core.flow.content.FieldContentParserMap;
import com.lmlasmo.gioscito.core.flow.content.FieldContentTransformerComposite;
import com.lmlasmo.gioscito.core.flow.content.FieldContentTransformerCompositeMap;
import com.lmlasmo.gioscito.core.flow.content.FieldContentValidatorComposite;
import com.lmlasmo.gioscito.core.flow.content.FieldContentValidatorCompositeMap;
import com.lmlasmo.gioscito.core.schema.CollectionSchema;
import com.lmlasmo.gioscito.core.schema.StructSchema;

import lombok.NonNull;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
public class ContentProcessorResolver {

	@NonNull private FieldContentParserResolver fieldParserResolver;
	@NonNull private FieldContentValidatorResolver fieldValidationResolver;
	@NonNull private FieldContentTransformerResolver fieldTransformerResolver;
	@NonNull private AttributeContentResolver attributeResolver;
	
	public ContentProcessorResolver(@NonNull GioscitoContext context) {
		this.fieldParserResolver = new FieldContentParserResolver(context);
		this.fieldValidationResolver = new FieldContentValidatorResolver(context);
		this.fieldTransformerResolver = new FieldContentTransformerResolver(context);
		this.attributeResolver = new AttributeContentResolver(context);
	}
	
	public ContentProcessor resolve(CollectionSchema collectionSchema) {
		return resolve((StructSchema) collectionSchema);
	}
	
	public ContentProcessor resolve(StructSchema structSchema) {
		String name = structSchema.getName();
		
		FieldContentParserMap parserMap = resolveFieldParser(structSchema);
		
		FieldContentValidatorCompositeMap fieldValidatorRegistry = resolveFieldValidators(structSchema);
		FieldContentTransformerCompositeMap fieldTransformerRegistry = resolveFieldTransformers(structSchema);
		
		Set<AttributeContentValidator> attributeValidators = new LinkedHashSet<>();
		Set<AttributeContentTransformer> attributeTransformer = new LinkedHashSet<>();
		
		boolean isCollection = false;
		
		if(structSchema instanceof CollectionSchema collectionSchema) {
			isCollection = true;
			
			attributeValidators = attributeResolver.resolveValidators(collectionSchema);
			attributeTransformer = attributeResolver.resolveTransformer(collectionSchema);
		}

		ContentParser collectionParser = new ContentParser(parserMap);
		ContentValidator collectionValidator = new ContentValidator(fieldValidatorRegistry, attributeValidators);
		ContentTransformer collectionTransformer = new ContentTransformer(fieldTransformerRegistry, attributeTransformer);
		
		return new ContentProcessor(name, collectionParser, collectionValidator, collectionTransformer, isCollection);
	}
	
	private FieldContentValidatorCompositeMap resolveFieldValidators(StructSchema structSchema) {
		Set<FieldContentValidatorComposite> validatorComposites = structSchema.getFields()
				.stream()
				.map(f -> fieldValidationResolver.resolve(f))
				.collect(Collectors.toSet());
		
		return new FieldContentValidatorCompositeMap(validatorComposites);
	}
	
	private FieldContentTransformerCompositeMap resolveFieldTransformers(StructSchema structSchema) {
		Set<FieldContentTransformerComposite> transformerComposites = structSchema.getFields()
				.stream()
				.map(f -> fieldTransformerResolver.resolve(f))
				.collect(Collectors.toSet());
		
		return new FieldContentTransformerCompositeMap(transformerComposites);
	}
	
	private FieldContentParserMap resolveFieldParser(StructSchema structSchema) {
		Map<String, FieldContentParser> parserMap = structSchema.getFields()
				.stream()
				.map(f -> Map.entry(f.getName(), fieldParserResolver.resolve(f)))
				.collect(Collectors.toMap(Entry::getKey, Entry::getValue));
		
		return new FieldContentParserMap(parserMap);
	}
	
}