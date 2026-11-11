package com.lmlasmo.gioscito.registration;

import com.lmlasmo.gioscito.core.schema.compiler.DefaultPropertyRegistration;
import com.lmlasmo.gioscito.core.schema.compiler.parser.DefaultPropertyOptionParserRegistry;
import com.lmlasmo.gioscito.core.schema.compiler.postprocess.DefaultPropertyOptionValidatorRegistry;
import com.lmlasmo.gioscito.core.util.AbstractRegistration;
import com.lmlasmo.gioscito.schema.property.defaultoption.impl.NowOption;
import com.lmlasmo.gioscito.schema.property.defaultoption.impl.RandomIntegerOption;
import com.lmlasmo.gioscito.schema.property.defaultoption.impl.UUIDOption;

public class DefaultPropertyCommonModule extends AbstractRegistration implements DefaultPropertyRegistration {
	
	@Override
	public void register() {
		register(get(DefaultPropertyOptionParserRegistry.class));
		register(get(DefaultPropertyOptionValidatorRegistry.class));
	}
	
	protected void register(DefaultPropertyOptionParserRegistry registry) {
		registry.add(NowOption.optionParser())
		.add(UUIDOption.optionParser())
		.add(RandomIntegerOption.optionParser());
	}
	
	protected void register(DefaultPropertyOptionValidatorRegistry registry) {
		if(registry == null) return;
		
		registry.add(NowOption.optionValidator())
		.add(UUIDOption.optionValidator())
		.add(RandomIntegerOption.optionValidator());
	}

}
