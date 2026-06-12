package com.lmlasmo.gioscito.scheme.type;

import com.lmlasmo.gioscito.core.scheme.compiler.parser.FieldParserRegistry;
import com.lmlasmo.gioscito.core.scheme.compiler.postprocess.ComponentTransformerRegistry;
import com.lmlasmo.gioscito.core.scheme.compiler.postprocess.ComponentValidatorRegistry;
import com.lmlasmo.gioscito.scheme.type.support.ArraySchemeTransformer;
import com.lmlasmo.gioscito.scheme.type.support.ArraySchemeValidator;
import com.lmlasmo.gioscito.scheme.type.support.ArrayTypeParser;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;

@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class ArrayTypeSupport {
	
	public static ArrayTypeParser typeParser(FieldParserRegistry registry) {
		return new ArrayTypeParser(registry);
	}
	
	public static ArraySchemeValidator schemeValidator(ComponentValidatorRegistry registry) {
		return new ArraySchemeValidator(registry);
	}
	
	public static ArraySchemeTransformer schemeTransformer(ComponentTransformerRegistry registry) {
		return new ArraySchemeTransformer(registry);
	}

}
