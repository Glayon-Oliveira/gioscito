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
import com.lmlasmo.gioscito.core.schema.model.CollectionSchema;
import com.lmlasmo.gioscito.core.schema.model.FieldSchema;
import com.lmlasmo.gioscito.core.schema.model.FullSchema;
import com.lmlasmo.gioscito.core.schema.ArrayType;
import com.lmlasmo.gioscito.core.schema.StructType;
import com.lmlasmo.gioscito.core.system.SystemField;

import lombok.NonNull;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
public abstract class AbstractPsQueryProducerAssembler {

	@NonNull private Set<SystemField> systemFields;
	@NonNull private FieldContentParserFactoryRegistry parserRegistry;
	
	public PsQueryProducerMap<? extends PsQueryProducer> assemble(FullSchema schema) {
		Set<PsQueryProducer> producers = new HashSet<>();
		
		for(CollectionSchema collection: schema.getCollections()) {
			String collectionName = collection.getName();
			
			FieldContentParserMap parserMap = createParserMap(collection);
			UnknownFieldVerifier verifier = new UnknownFieldVerifier(collection, systemFields);
			
			producers.add(assemble(collectionName, systemFields, verifier, parserMap));
		}
		
		return new PsQueryProducerMap<>(producers);
	}
	
	protected abstract PsQueryProducer assemble(String collectionName, Set<SystemField> systemFields,
			UnknownFieldVerifier fieldVerifier, FieldContentParserMap contentParserMap);
	
	private FieldContentParserMap createParserMap(CollectionSchema collection) {
		Map<String, FieldContentParser> parsers = new HashMap<>();
		
		for(FieldSchema field: collection.getFields()) {
			for(String fieldPath: UnknownFieldVerifier.extractPaths(field)) {
				FieldContentParser parser = createFieldParser(fieldPath, field);
				parsers.put(fieldPath, parser);
			}
		}
		
		return new FieldContentParserMap(parsers);
	}
	
	private FieldContentParser createFieldParser(String fieldPath, FieldSchema field) {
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
				field = extractField(structType.getStructSchema().getFields(), tokens);
			}
		}
		
		FieldSchema finalField = field;
		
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
	
	private FieldSchema extractField(Set<FieldSchema> fields, List<String> tokens) {
		String nestedKey = tokens.remove(0);
		
		FieldSchema field = fields.stream()
				.filter(f -> f.getName().equals(nestedKey))
				.findFirst()
				.get();
		
		return field;
	}
	
}
