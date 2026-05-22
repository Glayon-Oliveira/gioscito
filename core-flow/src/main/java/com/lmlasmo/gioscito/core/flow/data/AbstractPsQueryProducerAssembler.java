package com.lmlasmo.gioscito.core.flow.data;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import com.lmlasmo.gioscito.core.content.FieldContentParserMap;
import com.lmlasmo.gioscito.core.content.compiler.factory.FieldContentParserFactoryRegistry;
import com.lmlasmo.gioscito.core.content.model.FieldContentParser;
import com.lmlasmo.gioscito.core.content.model.ParserResult;
import com.lmlasmo.gioscito.core.flow.crud.content.UnknownFieldVerifier;
import com.lmlasmo.gioscito.core.scheme.model.CollectionScheme;
import com.lmlasmo.gioscito.core.scheme.model.FieldScheme;
import com.lmlasmo.gioscito.core.scheme.model.FullScheme;
import com.lmlasmo.gioscito.core.scheme.model.impl.ArrayType;
import com.lmlasmo.gioscito.core.scheme.model.impl.StructType;
import com.lmlasmo.gioscito.core.system.SystemField;

import lombok.NonNull;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
public abstract class AbstractPsQueryProducerAssembler {

	@NonNull private Set<SystemField> systemFields;
	@NonNull private FieldContentParserFactoryRegistry parserRegistry;
	
	public PsQueryProducerMap<? extends PsQueryProducer> assemble(FullScheme scheme) {
		Set<PsQueryProducer> producers = new HashSet<>();
		
		for(CollectionScheme collection: scheme.getCollections()) {
			String collectionName = collection.getName();
			
			FieldContentParserMap parserMap = createParserMap(collection);
			UnknownFieldVerifier verifier = new UnknownFieldVerifier(collection, systemFields);
			
			producers.add(assemble(collectionName, systemFields, verifier, parserMap));
		}
		
		return new PsQueryProducerMap<>(producers);
	}
	
	protected abstract PsQueryProducer assemble(String collectionName, Set<SystemField> systemFields,
			UnknownFieldVerifier fieldVerifier, FieldContentParserMap contentParserMap);
	
	private FieldContentParserMap createParserMap(CollectionScheme collection) {
		Map<String, FieldContentParser> parsers = new HashMap<>();
		
		for(FieldScheme field: collection.getFields()) {
			for(String fieldPath: UnknownFieldVerifier.extractFieldInnerKeys(field)) {
				FieldContentParser parser = createFieldParser(fieldPath, field);
				parsers.put(fieldPath, parser);
			}
		}
		
		return new FieldContentParserMap(parsers);
	}
	
	private FieldContentParser createFieldParser(String fieldPath, FieldScheme field) {
		FieldContentParser parser = null;
		
		List<String> tokens = new ArrayList<>(Arrays.asList(fieldPath.split("\\.")));
		
		if(tokens.size() >= 1 && tokens.get(0).equals(field.getName())) {
			tokens.remove(0);
		}
		
		while(!tokens.isEmpty()) {
			StructType structType = null;
			
			if(field.getType() instanceof ArrayType arrayType && arrayType.getSubType() instanceof StructType) {
				structType = (StructType) arrayType.getSubType();
			}else if(field.getType() instanceof StructType) {
				structType = (StructType) field.getType();
			}
			
			if(structType != null) {
				field = extractField(structType.getStructScheme().getFields(), tokens);
			}
		}
		
		FieldScheme finalField = field;
		
		if(finalField.getType() instanceof ArrayType || finalField.getType() instanceof StructType) {
			parser = value -> ParserResult.ok(value);
		}else {
			parser = parserRegistry.getFactories()
					.stream()
					.filter(f -> f.supports(finalField))
					.map(f -> f.create(finalField))
					.findFirst()
					.orElse(value -> ParserResult.ok(value));
		}
		
		return parser;
	}
	
	private FieldScheme extractField(Set<FieldScheme> fields, List<String> tokens) {
		String innerName = tokens.remove(0);
		
		FieldScheme field = fields.stream()
				.filter(f -> f.getName().equals(innerName))
				.findFirst()
				.get();
		
		return field;
	}
	
}
