package com.lmlasmo.gioscito.core.content.compiler;

import java.util.Map;
import java.util.Map.Entry;
import java.util.Set;
import java.util.stream.Collectors;

import com.lmlasmo.gioscito.core.content.CollectionContentParser;
import com.lmlasmo.gioscito.core.content.CollectionContentProcessor;
import com.lmlasmo.gioscito.core.content.CollectionContentTransformer;
import com.lmlasmo.gioscito.core.content.CollectionContentValidator;
import com.lmlasmo.gioscito.core.content.FieldContentParserMap;
import com.lmlasmo.gioscito.core.content.FieldContentTransformerComposite;
import com.lmlasmo.gioscito.core.content.FieldContentTransformerCompositeMap;
import com.lmlasmo.gioscito.core.content.FieldContentValidatorComposite;
import com.lmlasmo.gioscito.core.content.FieldContentValidatorCompositeMap;
import com.lmlasmo.gioscito.core.content.model.AttributeContentTransformer;
import com.lmlasmo.gioscito.core.content.model.AttributeContentValidator;
import com.lmlasmo.gioscito.core.content.model.FieldContentParser;
import com.lmlasmo.gioscito.core.scheme.model.CollectionScheme;

import lombok.NonNull;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
public class CollectionContentResolver {

	@NonNull private FieldContentParserResolver fieldParserResolver;
	@NonNull private FieldContentValidatorResolver fieldValidationResolver;
	@NonNull private FieldContentTransformerResolver fieldTransformerResolver;
	@NonNull private AttributeContentResolver attributeResolver;
	
	public CollectionContentProcessor resolve(CollectionScheme collectionScheme) {
		String name = collectionScheme.getName();
		
		FieldContentParserMap parserMap = resolveFieldParser(collectionScheme);
		
		FieldContentValidatorCompositeMap fieldValidatorRegistry = resolveFieldValidators(collectionScheme);
		FieldContentTransformerCompositeMap fieldTransformerRegistry = resolveFieldTransformers(collectionScheme);
		
		Set<AttributeContentValidator> attributeValidators = attributeResolver.resolveValidators(collectionScheme);
		Set<AttributeContentTransformer> attributeTransformer = attributeResolver.resolveTransformer(collectionScheme);

		CollectionContentParser collectionParser = new CollectionContentParser(parserMap);
		CollectionContentValidator collectionValidator = new CollectionContentValidator(fieldValidatorRegistry, attributeValidators);
		CollectionContentTransformer collectionTransformer = new CollectionContentTransformer(name, fieldTransformerRegistry, attributeTransformer);
		
		return new CollectionContentProcessor(name, collectionParser, collectionValidator, collectionTransformer);
	}
	
	private FieldContentValidatorCompositeMap resolveFieldValidators(CollectionScheme collectionScheme) {
		Set<FieldContentValidatorComposite> validatorComposites = collectionScheme.getFields()
				.stream()
				.map(f -> fieldValidationResolver.resolve(f))
				.collect(Collectors.toSet());
		
		return new FieldContentValidatorCompositeMap(validatorComposites);
	}
	
	private FieldContentTransformerCompositeMap resolveFieldTransformers(CollectionScheme collectionScheme) {
		Set<FieldContentTransformerComposite> transformerComposites = collectionScheme.getFields()
				.stream()
				.map(f -> fieldTransformerResolver.resolve(f))
				.collect(Collectors.toSet());
		
		return new FieldContentTransformerCompositeMap(transformerComposites);
	}
	
	private FieldContentParserMap resolveFieldParser(CollectionScheme collectionScheme) {
		Map<String, FieldContentParser> parserMap = collectionScheme.getFields()
				.stream()
				.map(f -> Map.entry(f.getName(), fieldParserResolver.resolve(f)))
				.collect(Collectors.toMap(Entry::getKey, Entry::getValue));
		
		return new FieldContentParserMap(parserMap);
	}
	
}