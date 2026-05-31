package com.lmlasmo.gioscito.core.scheme.compiler;

import java.io.File;
import java.io.InputStream;
import java.util.Map;

import com.lmlasmo.gioscito.core.scheme.compiler.postprocess.SchemeProcessor;
import com.lmlasmo.gioscito.core.scheme.model.FullScheme;

import lombok.NonNull;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
public class SchemeGenerator {
	
	@NonNull private SchemeLoader loader;
	@NonNull private FullSchemeAssembler schemeAssembler;
	@NonNull private SchemeProcessor processor;

	public FullScheme generate(File file) {
		Map<String, Object> roughScheme = loader.load(file);
		
		return generate(roughScheme);
	}
	
	public FullScheme generate(InputStream stream) {
		Map<String, Object> roughScheme = loader.load(stream);
		
		return generate(roughScheme);
	}
	
	public FullScheme generate(Map<String, Object> roughScheme) {
		FullScheme fullScheme = schemeAssembler.assemble(roughScheme);
		fullScheme = processor.process(fullScheme);
		
		return fullScheme;
	}
	
	public static SchemeGeneratorBuilder newBuilder() {
		return SchemeGeneratorBuilder.newInstance();
	}
	
	public static SchemeGeneratorBuilder newBuilder(SchemeLoader loader) {
		return SchemeGeneratorBuilder.newInstance(loader);
	}
	
}
