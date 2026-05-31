package com.lmlasmo.gioscito.core.schema.compiler;

import java.io.File;
import java.io.InputStream;
import java.util.Map;

import com.lmlasmo.gioscito.core.schema.compiler.postprocess.SchemaProcessor;
import com.lmlasmo.gioscito.core.schema.model.FullSchema;

import lombok.NonNull;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
public class SchemaGenerator {
	
	@NonNull private SchemaLoader loader;
	@NonNull private FullSchemaAssembler schemaAssembler;
	@NonNull private SchemaProcessor processor;

	public FullSchema generate(File file) {
		Map<String, Object> roughSchema = loader.load(file);
		
		return generate(roughSchema);
	}
	
	public FullSchema generate(InputStream stream) {
		Map<String, Object> roughSchema = loader.load(stream);
		
		return generate(roughSchema);
	}
	
	public FullSchema generate(Map<String, Object> roughSchema) {
		FullSchema fullSchema = schemaAssembler.assemble(roughSchema);
		fullSchema = processor.process(fullSchema);
		
		return fullSchema;
	}
	
	public static SchemaGeneratorBuilder newBuilder() {
		return SchemaGeneratorBuilder.newInstance();
	}
	
	public static SchemaGeneratorBuilder newBuilder(SchemaLoader loader) {
		return SchemaGeneratorBuilder.newInstance(loader);
	}
	
}
