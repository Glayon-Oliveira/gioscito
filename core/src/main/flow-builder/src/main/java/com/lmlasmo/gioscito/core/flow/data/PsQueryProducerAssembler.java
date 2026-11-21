package com.lmlasmo.gioscito.core.flow.data;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

import com.lmlasmo.gioscito.core.GioscitoContext;
import com.lmlasmo.gioscito.core.flow.content.FieldContentParser;
import com.lmlasmo.gioscito.core.flow.content.FieldContentParserMap;
import com.lmlasmo.gioscito.core.flow.content.UnknownFieldVerifier;
import com.lmlasmo.gioscito.core.flow.content.compiler.FieldContentParserResolver;
import com.lmlasmo.gioscito.core.flow.content.compiler.factory.FieldContentParserFactoryRegistry;
import com.lmlasmo.gioscito.core.schema.FieldSchema;
import com.lmlasmo.gioscito.core.schema.StructSchema;
import com.lmlasmo.gioscito.core.schema.SystemField;

import lombok.NonNull;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
public class PsQueryProducerAssembler {

	@NonNull private Set<SystemField> systemFields;
	@NonNull private FieldContentParserFactoryRegistry parserRegistry;
	
	public PsQueryProducerAssembler(@NonNull GioscitoContext context) {
		this(
			new HashSet<>(context.getCollectionReservedFieldNames()),
			context.getFieldContentParserFactoryRegistry()
		);
	}
	
	public PsQueryProducer assemble(StructSchema struct) {
		return assemble(struct, Set.of());
	}
	
	public PsQueryProducer assemble(StructSchema struct, Set<String> ignoredFields) {
		String structName = struct.getName();
		
		FieldContentParserMap parserMap = createParserMap(struct);
		UnknownFieldVerifier verifier = new UnknownFieldVerifier(struct, ignoredFields, systemFields);
		
		return new PsQueryProducer(structName, systemFields, verifier, parserMap);
	}
	
	private FieldContentParserMap createParserMap(StructSchema collection) {
		Map<String, FieldContentParser> parsers = new HashMap<>();
		
		for(FieldSchema field: collection.getFields()) {
			FieldContentParserResolver resolver = new FieldContentParserResolver(parserRegistry);
			
			parsers.put(field.getName(), resolver.resolve(field));
		}
		
		return new FieldContentParserMap(parsers);
	}
	
}
