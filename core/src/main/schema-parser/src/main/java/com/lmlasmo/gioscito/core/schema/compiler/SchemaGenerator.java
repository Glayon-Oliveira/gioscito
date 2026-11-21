package com.lmlasmo.gioscito.core.schema.compiler;

import java.io.File;
import java.io.InputStream;
import java.util.Map;

import com.lmlasmo.gioscito.core.GioscitoContext;
import com.lmlasmo.gioscito.core.schema.FullSchema;
import com.lmlasmo.gioscito.core.schema.compiler.postprocess.SchemaProcessor;

import lombok.AllArgsConstructor;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
@AllArgsConstructor
public class SchemaGenerator {
	
	private SchemaLoader loader;
	@NonNull private FullSchemaAssembler schemaAssembler;
	@NonNull private SchemaProcessor processor;
	
	public SchemaGenerator(@NonNull SchemaLoader loader, @NonNull GioscitoContext context) {
		this(
			loader,
			new FullSchemaAssembler(context),
			new SchemaProcessor(context)
		);
	}

	public FullSchema generate(File file) {
		if(loader == null) {
			throw new IllegalStateException("Schema loader wat not provided");
		}
		
		Map<String, Object> roughSchema = loader.load(file);
		
		return generate(roughSchema);
	}
	
	public FullSchema generate(InputStream stream) {
		if(loader == null) {
			throw new IllegalStateException("Schema loader wat not provided");
		}
		
		Map<String, Object> roughSchema = loader.load(stream);
		
		return generate(roughSchema);
	}
	
	public FullSchema generate(Map<String, Object> roughSchema) {
		FullSchema fullSchema = schemaAssembler.assemble(roughSchema);
		fullSchema = processor.process(fullSchema);
		
		return fullSchema;
	}
	
}
