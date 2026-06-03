package com.lmlasmo.gioscito.schema.property.defaultproperty.options;

import java.util.Set;

import com.lmlasmo.gioscito.core.schema.model.FieldType;
import com.lmlasmo.gioscito.schema.property.defaultproperty.DefaultPropertyOption;
import com.lmlasmo.gioscito.schema.property.defaultproperty.DefaultPropertyOptionParser;
import com.lmlasmo.gioscito.schema.property.defaultproperty.DefaultPropertyOptionValidator;
import com.lmlasmo.gioscito.schema.type.DateTimeType;
import com.lmlasmo.gioscito.schema.type.DateType;
import com.lmlasmo.gioscito.schema.type.TimeType;

import lombok.Getter;

@Getter
public class NowOptionSupport {
	
	public static class OptionParser implements DefaultPropertyOptionParser {
		
		public static final String NAME = "now";
		
		@Override
		public boolean matcher(Object option) {
			return option.equals(NAME);
		}

		@Override
		public DefaultPropertyOption parse(Object option) {
			return new NowOption();
		}
		
	}
	
	
	
	public static class OptionValidator implements DefaultPropertyOptionValidator {
		
		@Override
		public Set<Class<? extends FieldType>> supportedTypes() {
			return Set.of(
					DateType.class,
					TimeType.class,
					DateTimeType.class
					);
		}
		
		@Override
		public Class<? extends DefaultPropertyOption> optionType() {
			return NowOption.class;
		}
		
	}
	
}
