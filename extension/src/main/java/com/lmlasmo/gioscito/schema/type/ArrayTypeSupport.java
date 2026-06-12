package com.lmlasmo.gioscito.schema.type;

import com.lmlasmo.gioscito.core.schema.compiler.parser.FieldParserRegistry;
import com.lmlasmo.gioscito.core.schema.compiler.postprocess.ComponentTransformerRegistry;
import com.lmlasmo.gioscito.core.schema.compiler.postprocess.ComponentValidatorRegistry;
import com.lmlasmo.gioscito.schema.type.support.ArraySchemaTransformer;
import com.lmlasmo.gioscito.schema.type.support.ArraySchemaValidator;
import com.lmlasmo.gioscito.schema.type.support.ArrayTypeParser;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;

@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class ArrayTypeSupport {
	
	public static ArrayTypeParser typeParser(FieldParserRegistry registry) {
		return new ArrayTypeParser(registry);
	}
	
	public static ArraySchemaValidator schemaValidator(ComponentValidatorRegistry registry) {
		return new ArraySchemaValidator(registry);
	}
	
	public static ArraySchemaTransformer schemaTransformer(ComponentTransformerRegistry registry) {
		return new ArraySchemaTransformer(registry);
	}

}
