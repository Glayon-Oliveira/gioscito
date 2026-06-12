package com.lmlasmo.gioscito.registration;

import java.util.Set;

import com.lmlasmo.gioscito.core.content.compiler.factory.FieldContentParserFactoryRegistry;
import com.lmlasmo.gioscito.core.content.compiler.factory.FieldContentTransformerFactoryRegistry;
import com.lmlasmo.gioscito.core.content.compiler.factory.FieldContentValidatorFactoryRegistry;
import com.lmlasmo.gioscito.core.content.compiler.registration.FieldContentParserRegistration;
import com.lmlasmo.gioscito.core.content.compiler.registration.FieldContentTransformerRegistration;
import com.lmlasmo.gioscito.core.content.compiler.registration.FieldContentValidatorRegistration;
import com.lmlasmo.gioscito.core.scheme.compiler.parser.FieldParserRegistry;
import com.lmlasmo.gioscito.core.scheme.compiler.postprocess.ComponentValidatorRegistry;
import com.lmlasmo.gioscito.core.scheme.compiler.registration.ComponentValidatorRegistration;
import com.lmlasmo.gioscito.core.scheme.compiler.registration.FieldParserRegistration;
import com.lmlasmo.gioscito.core.util.AbstractRegistration;
import com.lmlasmo.gioscito.scheme.property.defaultoption.DefaultPropertyOptionParserRegistry;
import com.lmlasmo.gioscito.scheme.property.defaultoption.DefaultPropertyOptionValidatorRegistry;
import com.lmlasmo.gioscito.scheme.property.defaultoption.impl.NowOption;
import com.lmlasmo.gioscito.scheme.property.defaultoption.impl.RandomIntegerOption;
import com.lmlasmo.gioscito.scheme.property.defaultoption.impl.UUIDOption;
import com.lmlasmo.gioscito.scheme.property.support.DefaultContentTransformerFactory;
import com.lmlasmo.gioscito.scheme.property.support.DefaultPropertyParser;
import com.lmlasmo.gioscito.scheme.property.support.DefaultSchemeValidator;

public class DefaultPropertyModule extends AbstractRegistration implements FieldParserRegistration, ComponentValidatorRegistration,
	FieldContentTransformerRegistration, FieldContentParserRegistration, FieldContentValidatorRegistration {
	
	public DefaultPropertyModule() {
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
		DefaultSchemeValidator validator = new DefaultSchemeValidator(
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
