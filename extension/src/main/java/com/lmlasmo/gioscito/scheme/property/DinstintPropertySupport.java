package com.lmlasmo.gioscito.scheme.property;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

import com.lmlasmo.gioscito.core.content.compiler.factory.PropertyContentTransformerFactory;
import com.lmlasmo.gioscito.core.content.model.FieldPropertyContentTransformer;
import com.lmlasmo.gioscito.core.scheme.compiler.parser.FieldPropertyParser;
import com.lmlasmo.gioscito.core.scheme.compiler.parser.FieldPropertyParserResult;
import com.lmlasmo.gioscito.core.scheme.model.FieldProperty;
import com.lmlasmo.gioscito.core.scheme.model.FieldScheme;
import com.lmlasmo.gioscito.core.scheme.model.FieldType;
import com.lmlasmo.gioscito.core.scheme.model.impl.ArrayType;
import com.lmlasmo.gioscito.scheme.util.ResultErrorHelper;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;

@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class DinstintPropertySupport {

	public static class PropertyParser implements FieldPropertyParser {

		@Override
		public boolean matcher(String key) {
			return key.equals("distinct");
		}

		@Override
		public FieldPropertyParserResult<? extends FieldProperty> parse(Object value) {
			boolean active = true;
			
			if(value != null) {
				if(value instanceof Boolean bool) {
					active = bool;
				}else {
					return ResultErrorHelper.mountPropertyError("Distint", "Expected a boolean value. Default: true");
				}
			}
			
			return new FieldPropertyParserResult<>(new DistinctProperty(active));
		}

		@Override
		public Set<Class<? extends FieldType>> supportedTypes() {
			return Set.of(ArrayType.class);
		}
		
	}
	
	
	
	public static class TransformerFactory implements PropertyContentTransformerFactory {
		
		@Override
		public FieldPropertyContentTransformer create(FieldScheme fieldScheme) {
			return value -> {
				if(value instanceof Collection<?> array) {
					List<Object> distinctList = array.stream()
							.distinct()
							.collect(Collectors.toCollection(ArrayList::new));
					
					return distinctList;
				}
				
				return value;
			};
		}

		@Override
		public boolean supports(FieldProperty property) {
			return property instanceof DistinctProperty distinct && distinct.isActive();
		}
		
		@Override
		public Set<ContentInnerOption> innerOptions() {
			return Set.of(ContentInnerOption.ON_ARRAY);
		}
		
	}
	
}
