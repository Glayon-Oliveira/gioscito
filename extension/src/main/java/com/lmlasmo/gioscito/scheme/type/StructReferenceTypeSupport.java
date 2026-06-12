package com.lmlasmo.gioscito.scheme.type;

import com.lmlasmo.gioscito.core.scheme.compiler.postprocess.ComponentTransformerRegistry;
import com.lmlasmo.gioscito.scheme.type.support.StructReferenceSchemeTransformer;
import com.lmlasmo.gioscito.scheme.type.support.StructReferenceSchemeValidator;
import com.lmlasmo.gioscito.scheme.type.support.StructReferenceTypeParser;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;

@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class StructReferenceTypeSupport {
	
	public static StructReferenceTypeParser typeParser() {
		return new StructReferenceTypeParser();
	}
	
	public static StructReferenceSchemeValidator schemeValidator() {
		return new StructReferenceSchemeValidator();
	}
	
	public static StructReferenceSchemeTransformer schemeTransformer(ComponentTransformerRegistry registry) {
		return new StructReferenceSchemeTransformer(registry);
	}

}
