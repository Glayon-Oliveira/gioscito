package com.lmlasmo.gioscito.schema.type;

import com.lmlasmo.gioscito.core.schema.compiler.postprocess.ComponentTransformerRegistry;
import com.lmlasmo.gioscito.schema.type.support.StructReferenceSchemaTransformer;
import com.lmlasmo.gioscito.schema.type.support.StructReferenceSchemaValidator;
import com.lmlasmo.gioscito.schema.type.support.StructReferenceTypeParser;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;

@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class StructReferenceTypeSupport {

	public static StructReferenceTypeParser typeParser() {
		return new StructReferenceTypeParser();
	}
	
	public static StructReferenceSchemaValidator schemaValidator() {
		return new StructReferenceSchemaValidator();
	}

	public static StructReferenceSchemaTransformer schemaTransformer(ComponentTransformerRegistry registry) {
		return new StructReferenceSchemaTransformer(registry);
	}
	
}
