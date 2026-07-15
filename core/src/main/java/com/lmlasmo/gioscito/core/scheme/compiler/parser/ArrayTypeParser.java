package com.lmlasmo.gioscito.core.scheme.compiler.parser;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

import com.lmlasmo.gioscito.core.scheme.compiler.FieldTypeResolver;
import com.lmlasmo.gioscito.core.scheme.model.FieldType;
import com.lmlasmo.gioscito.core.scheme.model.impl.ArrayType;

import lombok.NonNull;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
public final class ArrayTypeParser implements ComponentParser<FieldTypeParserResult<ArrayType>> {

	private static final String REGEX = "^array:(.+)$";
	private static final Pattern PATTERN = Pattern.compile(REGEX);
	
	@NonNull private FieldParserRegistry registry;

	@Override
	public boolean matcher(String key) {
		return PATTERN.matcher(key.trim()).matches();
	}
	
	@Override
	public FieldTypeParserResult<ArrayType> parse(Object value) {
		Matcher matcher = PATTERN.matcher(value.toString().trim());
		
		String strSubType = (matcher.matches())
				? matcher.group(1)
				: null;
		
		if(strSubType == null || strSubType.isBlank()) {
			return mountError("The subtype cannot be empty");
		}
		
		if(matcher(strSubType)) {
			return mountError("The array type must has only one dimension");
		}
		
		FieldTypeParserResult<? extends FieldType> parserResult = new FieldTypeResolver(registry)
				.resolve(strSubType);
		
		if(parserResult.isFailure()) {
			return mountError("SubType '%s' show error".formatted(strSubType), parserResult.getError());
		}
		
		return new FieldTypeParserResult<>(new ArrayType(parserResult.getValue()));
	}
	
	private FieldTypeParserResult<ArrayType> mountError(String message) {
		ComponentParserError error = new ComponentParserError("Array", message);
		return new FieldTypeParserResult<>(error);
	}
	
	private FieldTypeParserResult<ArrayType> mountError(String message, ComponentParserError subError) {
		ComponentParserError error = new ComponentParserError("Array", message, subError);
		return new FieldTypeParserResult<>(error);
	}

}
