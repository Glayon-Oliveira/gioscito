package com.lmlasmo.gioscito.registration;

import java.util.Set;

import com.lmlasmo.gioscito.core.flow.content.compiler.factory.FieldContentParserFactoryRegistry;
import com.lmlasmo.gioscito.core.flow.content.compiler.factory.FieldContentTransformerFactoryRegistry;
import com.lmlasmo.gioscito.core.flow.content.compiler.factory.FieldContentValidatorFactoryRegistry;
import com.lmlasmo.gioscito.core.flow.content.compiler.registration.FieldContentParserRegistration;
import com.lmlasmo.gioscito.core.flow.content.compiler.registration.FieldContentTransformerRegistration;
import com.lmlasmo.gioscito.core.flow.content.compiler.registration.FieldContentValidatorRegistration;
import com.lmlasmo.gioscito.core.schema.compiler.parser.FieldParserRegistry;
import com.lmlasmo.gioscito.core.schema.compiler.postprocess.ComponentValidatorRegistry;
import com.lmlasmo.gioscito.core.schema.compiler.registration.ComponentValidatorRegistration;
import com.lmlasmo.gioscito.core.schema.compiler.registration.FieldParserRegistration;
import com.lmlasmo.gioscito.core.util.AbstractRegistration;
import com.lmlasmo.gioscito.schema.property.defaultoption.DefaultPropertyOptionParserRegistry;
import com.lmlasmo.gioscito.schema.property.defaultoption.DefaultPropertyOptionValidatorRegistry;
import com.lmlasmo.gioscito.schema.property.defaultoption.impl.NowOption;
import com.lmlasmo.gioscito.schema.property.defaultoption.impl.RandomIntegerOption;
import com.lmlasmo.gioscito.schema.property.defaultoption.impl.UUIDOption;
import com.lmlasmo.gioscito.schema.property.support.DefaultContentTransformerFactory;
import com.lmlasmo.gioscito.schema.property.support.DefaultPropertyParser;
import com.lmlasmo.gioscito.schema.property.support.DefaultSchemaValidator;

public class DefaultPropertyCommonModule extends AbstractRegistration implements FieldParserRegistration, ComponentValidatorRegistration,
	FieldContentTransformerRegistration, FieldContentParserRegistration, FieldContentValidatorRegistration {
	
	public DefaultPropertyCommonModule() {
		setDenyNull(requires());
		
		add(DefaultPropertyOptionParserRegistry.open());
		add(DefaultPropertyOptionValidatorRegistry.open());
	}
	
	@SuppressWarnings("unchecked")
	@Override
	public Set<Class<?>> requires() {
		return merge(
				FieldParserRegistration.super.requires(),
				ComponentValidatorRegistration.super.requires(),
				FieldContentTransformerRegistration.super.requires(),
				FieldContentParserRegistration.super.requires(),
				FieldContentValidatorRegistration.super.requires(),
				Set.of(
						DefaultPropertyOptionParserRegistry.class,
						DefaultPropertyOptionValidatorRegistry.class
						)
				);
	}

	@Override
	public void register() {
		DefaultPropertyOptionParserRegistry optionParser = get(DefaultPropertyOptionParserRegistry.class);
		
		register(optionParser);
		register(get(DefaultPropertyOptionValidatorRegistry.class));
		register(get(ComponentValidatorRegistry.class));
		register(get(FieldContentTransformerFactoryRegistry.class));
		
		register(get(FieldParserRegistry.class), optionParser);
	}
	
	protected void register(FieldParserRegistry fieldRegistry, DefaultPropertyOptionParserRegistry optionRegistry) {
		fieldRegistry.addProperty(new DefaultPropertyParser(optionRegistry));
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

	protected void register(ComponentValidatorRegistry registry) {
		DefaultSchemaValidator validator = new DefaultSchemaValidator(
				get(FieldContentParserFactoryRegistry.class),
				get(FieldContentValidatorFactoryRegistry.class),
				get(DefaultPropertyOptionValidatorRegistry.class)
				);
		
		registry.add(validator);
	}

	protected void register(FieldContentTransformerFactoryRegistry registry) {
		registry.addProperty(new DefaultContentTransformerFactory());
	}

}
