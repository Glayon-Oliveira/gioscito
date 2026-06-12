package com.lmlasmo.gioscito.scheme.type.support;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

import com.lmlasmo.gioscito.core.scheme.compiler.FieldTypeResolver;
import com.lmlasmo.gioscito.core.scheme.compiler.parser.ComponentParserError;
import com.lmlasmo.gioscito.core.scheme.compiler.parser.FieldParserRegistry;
import com.lmlasmo.gioscito.core.scheme.compiler.parser.FieldTypeParser;
import com.lmlasmo.gioscito.core.scheme.compiler.parser.FieldTypeParserResult;
import com.lmlasmo.gioscito.core.scheme.model.FieldType;
import com.lmlasmo.gioscito.core.scheme.model.impl.ArrayType;
import com.lmlasmo.gioscito.scheme.util.ResultErrorHelper;

import lombok.NonNull;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
public class ArrayTypeParser implements FieldTypeParser {

	private static final String REGEX = "^array:(.+)$";
	private static final Pattern PATTERN = Pattern.compile(REGEX);
	
	@NonNull private FieldParserRegistry registry;

	@Override
	public boolean matcher(String key) {
		return PATTERN.matcher(key.trim()).matches();
	}
	
	@Override
	public FieldTypeParserResult<? extends FieldType> parse(Object value) {
		Matcher matcher = PATTERN.matcher(value.toString());
		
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
	
	private FieldTypeParserResult<? extends FieldType> mountError(String message) {
		return ResultErrorHelper.mountTypeError("Array", message);
	}
	
	private FieldTypeParserResult<? extends FieldType> mountError(String message, ComponentParserError subError) {
		return ResultErrorHelper.mountTypeError("Array", message, subError);
	}

}
