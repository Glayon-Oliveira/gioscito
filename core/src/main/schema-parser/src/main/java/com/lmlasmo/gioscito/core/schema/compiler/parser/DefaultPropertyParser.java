package com.lmlasmo.gioscito.core.schema.compiler.parser;

import java.util.Map;
import java.util.Map.Entry;
import java.util.Set;
import java.util.function.UnaryOperator;
import java.util.stream.Collectors;

import com.lmlasmo.gioscito.core.GioscitoContext;
import com.lmlasmo.gioscito.core.schema.ArrayType;
import com.lmlasmo.gioscito.core.schema.DefaultProperty;
import com.lmlasmo.gioscito.core.schema.DefaultPropertyOption;
import com.lmlasmo.gioscito.core.schema.FieldSchema;
import com.lmlasmo.gioscito.core.schema.FieldType;
import com.lmlasmo.gioscito.core.schema.StructReferenceType;
import com.lmlasmo.gioscito.core.schema.StructType;

import lombok.Getter;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
public class DefaultPropertyParser implements FieldPropertyParser {

	@NonNull private DefaultPropertyOptionParserRegistry registry;
	
	public DefaultPropertyParser(@NonNull GioscitoContext context) {
		this(context.getDefaultPropertyOptionParserRegistry());
	}
	
	@Override
	public boolean matcher(String key) {
		return key.equals("default");
	}

	@Override
	public FieldPropertyParserResult<DefaultProperty> parse(Object value) {
		if(value == null) { 
			return mountError("Value must be not null");
		}
		
		DefaultPropertyOptionParserResult result = null;
		DefaultPropertyOption option = null;
		String name = null;
		Object finalValue = value;
		
		if(value instanceof Map<?,?> map) {
			if(!map.containsKey("name")) {
				return mountError("The key 'name' is expected");
			}
			
			name = map.get("name").toString();
			
			Map<String, Object> optionConfig = map.entrySet()
					.stream()
					.filter(ey -> !ey.getKey().equals("name"))
					.collect(Collectors.toMap(ey -> ey.getKey().toString(), Entry::getValue));
			
			result = generateOptionParser(name, optionConfig);
		}
		
		if(finalValue instanceof String str && str.indexOf("\"") == 0 && str.lastIndexOf("\"") == str.length()-1) {
			finalValue = str.substring(1, str.length()-1);
		}else if(finalValue instanceof String str && str.startsWith("auto::")) {
			name = str.replaceFirst("auto::", "");
			result = generateOptionParser(str);
		}
		
		if(result == null && finalValue != null) {
			result = new DefaultPropertyOptionParserResult(new DefaultOption(finalValue));
		}
		
		if(result == null) {
			return mountError(
					"The auto generation option '%s' not found".formatted(name)
					);
		}
		
		if(result.isFailure()) {
			return mountError(
					"Failed generation of the option '%s'".formatted(name),
					result.getError()
					);
		}
		
		option = result.getValue();
		
		return new FieldPropertyParserResult<>(new DefaultProperty(option));
	}
	
	public Set<Class<? extends FieldType>> supportedTypes() {
		return Set.of();
	}
	
	public Set<Class<? extends FieldType>> rejectedTypes() {
		return Set.of(
				ArrayType.class,
				StructType.class,
				StructReferenceType.class
				);
	}
	
	private FieldPropertyParserResult<DefaultProperty> mountError(String message) {
		return new FieldPropertyParserResult<DefaultProperty>(
				new ComponentParserError("Default", message)
				);
	}
	
	private FieldPropertyParserResult<DefaultProperty> mountError(String message, ComponentParserError error) {
		return new FieldPropertyParserResult<DefaultProperty>(
				new ComponentParserError("Default", message, error)
				);
	}
	
	private DefaultPropertyOptionParserResult generateOptionParser(String name, Map<String, Object> value) {
		for(DefaultPropertyOptionParser parser: registry.getOptions()) {
			if(parser.matcher(name)) {
				return parser.parse(value);
			}
		}
		
		return null;
	}
	
	private DefaultPropertyOptionParserResult generateOptionParser(String value) {
		if(value.startsWith("auto::")) {
			for(DefaultPropertyOptionParser parser: registry.getOptions()) {
				String option = value.replaceFirst("auto::", "");
				
				if(parser.matcher(option)) {
					return parser.parse(option);
				}
			}
		}
		
		return null;
	}
	
	
	
	@RequiredArgsConstructor
	public static class DefaultOption implements DefaultPropertyOption  {
		
		@Getter private final String name = "default";
		@NonNull private Object defaultValue;

		@Override
		public UnaryOperator<Object> resolveDefault(FieldSchema field) {
			return value -> {
				return (value != null) ? value : defaultValue;
			};
		}
		
	}

}
