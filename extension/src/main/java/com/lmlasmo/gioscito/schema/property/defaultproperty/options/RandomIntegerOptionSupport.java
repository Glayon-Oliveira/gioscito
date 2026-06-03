package com.lmlasmo.gioscito.schema.property.defaultproperty.options;

import java.util.Set;

import com.lmlasmo.gioscito.core.schema.model.FieldType;
import com.lmlasmo.gioscito.schema.property.defaultproperty.DefaultPropertyOption;
import com.lmlasmo.gioscito.schema.property.defaultproperty.DefaultPropertyOptionParser;
import com.lmlasmo.gioscito.schema.property.defaultproperty.DefaultPropertyOptionValidator;
import com.lmlasmo.gioscito.schema.type.IntegerType;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;

@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class RandomIntegerOptionSupport {
	
	public static class OptionParser implements DefaultPropertyOptionParser {
		
		public static final String NAME = "random_integer";
		
		@Override
		public boolean matcher(Object option) {
			return option.equals(NAME);
		}

		@Override
		public DefaultPropertyOption parse(Object option) {
			return new RandomIntegerOption();
		}
		
	}
	
	
	
	public static class OptionValidator implements DefaultPropertyOptionValidator {
		
		@Override
		public Set<Class<? extends FieldType>> supportedTypes() {
			return Set.of(IntegerType.class);
		}
		
		@Override
		public Class<? extends DefaultPropertyOption> optionType() {
			return RandomIntegerOption.class;
		}
		
	}
	
}
