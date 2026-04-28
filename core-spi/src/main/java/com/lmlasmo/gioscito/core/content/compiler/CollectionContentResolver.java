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
import com.lmlasmo.gioscito.core.content.model.ResourceContentTransformer;
import com.lmlasmo.gioscito.core.content.model.ResourceContentValidator;
import com.lmlasmo.gioscito.core.scheme.model.CollectionScheme;
import com.lmlasmo.gioscito.core.scheme.model.FullScheme;

import lombok.NonNull;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
public class CollectionContentResolver {

	@NonNull private FieldContentParserResolver fieldParserResolver;
	@NonNull private FieldContentValidatorResolver fieldValidationResolver;
	@NonNull private FieldContentTransformerResolver fieldTransformerResolver;
	@NonNull private ResourceContentOperatorResolver resourceResolver;
	@NonNull private AttributeContentResolver attributeResolver;
	
	public CollectionContentProcessor resolve(FullScheme fullScheme, CollectionScheme collectionScheme) {
		String name = collectionScheme.getName();
		
		FieldContentParserMap parserMap = resolveFieldParser(fullScheme, collectionScheme);
		
		FieldContentValidatorCompositeMap fieldValidatorRegistry = resolveFieldValidators(fullScheme, collectionScheme);
		FieldContentTransformerCompositeMap fieldTransformerRegistry = resolveFieldTransformers(fullScheme, collectionScheme);
		
		Set<ResourceContentValidator> resourceValidators = resourceResolver.resolveValidators(fullScheme, collectionScheme);
		Set<ResourceContentTransformer> resourceTransformer = resourceResolver.resolveTransformers(fullScheme, collectionScheme);
		Set<AttributeContentValidator> attributeValidators = attributeResolver.resolveValidators(collectionScheme);
		Set<AttributeContentTransformer> attributeTransformer = attributeResolver.resolveTransformer(collectionScheme);

		CollectionContentParser collectionParser = new CollectionContentParser(parserMap);
		CollectionContentValidator collectionValidator = new CollectionContentValidator(fieldValidatorRegistry, attributeValidators, resourceValidators);
		CollectionContentTransformer collectionTransformer = new CollectionContentTransformer(name, fieldTransformerRegistry, resourceTransformer, attributeTransformer);
		
		return new CollectionContentProcessor(name, collectionParser, collectionValidator, collectionTransformer);
	}
	
	private FieldContentValidatorCompositeMap resolveFieldValidators(FullScheme fullScheme, CollectionScheme collectionScheme) {
		Set<FieldContentValidatorComposite> validatorComposites = collectionScheme.getFields()
				.stream()
				.map(f -> fieldValidationResolver.resolve(fullScheme, f))
				.collect(Collectors.toSet());
		
		return new FieldContentValidatorCompositeMap(validatorComposites);
	}
	
	private FieldContentTransformerCompositeMap resolveFieldTransformers(FullScheme fullScheme, CollectionScheme collectionScheme) {
		Set<FieldContentTransformerComposite> transformerComposites = collectionScheme.getFields()
				.stream()
				.map(f -> fieldTransformerResolver.resolve(fullScheme, f))
				.collect(Collectors.toSet());
		
		return new FieldContentTransformerCompositeMap(transformerComposites);
	}
	
	private FieldContentParserMap resolveFieldParser(FullScheme fullScheme, CollectionScheme collectionScheme) {
		Map<String, FieldContentParser> parserMap = collectionScheme.getFields()
				.stream()
				.map(f -> Map.entry(f.getName(), fieldParserResolver.resolve(fullScheme, f)))
				.collect(Collectors.toMap(Entry::getKey, Entry::getValue));
		
		return new FieldContentParserMap(parserMap);
	}
	
}