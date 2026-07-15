package com.lmlasmo.gioscito.scheme.property.support;

import java.util.Map;
import java.util.Set;
import java.util.function.UnaryOperator;

import com.lmlasmo.gioscito.core.scheme.compiler.parser.FieldPropertyParser;
import com.lmlasmo.gioscito.core.scheme.compiler.parser.FieldPropertyParserResult;
import com.lmlasmo.gioscito.core.scheme.model.FieldProperty;
import com.lmlasmo.gioscito.core.scheme.model.FieldScheme;
import com.lmlasmo.gioscito.core.scheme.model.FieldType;
import com.lmlasmo.gioscito.core.scheme.model.impl.ArrayType;
import com.lmlasmo.gioscito.core.scheme.model.impl.StructReferenceType;
import com.lmlasmo.gioscito.core.scheme.model.impl.StructType;
import com.lmlasmo.gioscito.scheme.property.DefaultProperty;
import com.lmlasmo.gioscito.scheme.property.defaultoption.DefaultPropertyOption;
import com.lmlasmo.gioscito.scheme.property.defaultoption.DefaultPropertyOptionParser;
import com.lmlasmo.gioscito.scheme.property.defaultoption.DefaultPropertyOptionParserRegistry;
import com.lmlasmo.gioscito.scheme.util.ResultErrorHelper;

import lombok.Getter;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
public class DefaultPropertyParser implements FieldPropertyParser {

	@NonNull private DefaultPropertyOptionParserRegistry registry;
	
	@Override
	public boolean matcher(String key) {
		return key.equals("default");
	}

	@Override
	public FieldPropertyParserResult<? extends FieldProperty> parse(Object value) {
		if(value == null) { 
			return mountError("Value must be not null");
		}
		
		DefaultPropertyOption option = null;
		
		Object finalValue = value;
		boolean preValidation = true;
		
		if(value instanceof Map<?,?> map) {
			if(!Set.of("value", "pre_validation").containsAll(map.keySet())) {
				return mountError("Expected options 'value' and 'pre_validation' (optional)");
			}
			
			finalValue = map.get("value");
			
			if(finalValue == null) {
				return mountError("The 'value' cannot be null or ausent");
			}
			
			Object preValidationObj = map.get("pre_validation");
			
			if(preValidationObj != null) {
				if(preValidationObj instanceof Boolean bool) {
					preValidation = bool;
				}else {
					return mountError("The 'pre_validation' expected boolean");
				}
			}
		}
		
		if(finalValue instanceof String str && str.indexOf("\"") == 0 && str.lastIndexOf("\"") == str.length()-1) {
			finalValue = str.substring(1, str.length()-1);
		}else if(finalValue instanceof String str && str.startsWith("auto::")) {
			option = generateOptionParser(finalValue.toString());
			
			if(option == null) {
				return mountError(
						"The auto generation option '%s' not found".
							formatted(finalValue.toString().replaceFirst("auto::", ""))
						);
			}
		}
		
		if(option == null) {
			option = new DefaultOption(finalValue);
		}
		
		return new FieldPropertyParserResult<>(new DefaultProperty(option, preValidation));
	}
	
	@Override
	public Set<Class<? extends FieldType>> supportedTypes() {
		return Set.of();
	}
	
	@Override
	public Set<Class<? extends FieldType>> rejectedTypes() {
		return Set.of(
				ArrayType.class,
				StructType.class,
				StructReferenceType.class
				);
	}
	
	private FieldPropertyParserResult<? extends FieldProperty> mountError(String message) {
		return ResultErrorHelper.mountPropertyError("Default", message);
	}
	
	private DefaultPropertyOption generateOptionParser(String value) {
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
		public UnaryOperator<Object> resolveDefault(FieldScheme field) {
			return value -> {
				return (value != null) ? value : defaultValue;
			};
		}
		
	}

}
