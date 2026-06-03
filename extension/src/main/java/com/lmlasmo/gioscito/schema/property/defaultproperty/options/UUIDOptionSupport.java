package com.lmlasmo.gioscito.schema.property.defaultproperty.options;

import java.util.Set;

import com.lmlasmo.gioscito.core.schema.model.FieldType;
import com.lmlasmo.gioscito.schema.property.defaultproperty.DefaultPropertyOption;
import com.lmlasmo.gioscito.schema.property.defaultproperty.DefaultPropertyOptionParser;
import com.lmlasmo.gioscito.schema.property.defaultproperty.DefaultPropertyOptionValidator;
import com.lmlasmo.gioscito.schema.type.StringType;
import com.lmlasmo.gioscito.schema.type.UUIDType;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;

@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class UUIDOptionSupport {
	
	public static class OptionParser implements DefaultPropertyOptionParser {
		
		public static final String NAME = "uuid";
		
		@Override
		public boolean matcher(Object option) {
			return option.equals(NAME);
		}

		@Override
		public DefaultPropertyOption parse(Object option) {
			return new UUIDOption();
		}
		
	}
	
	
	
	public static class OptionValidator implements DefaultPropertyOptionValidator {
		
		@Override
		public Set<Class<? extends FieldType>> supportedTypes() {
			return Set.of(StringType.class, UUIDType.class);
		}

		@Override
		public Class<? extends DefaultPropertyOption> optionType() {
			return UUIDOption.class;
		}
		
	}
	
}
