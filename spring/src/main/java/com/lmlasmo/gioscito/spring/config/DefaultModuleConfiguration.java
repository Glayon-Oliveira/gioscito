package com.lmlasmo.gioscito.spring.config;

import java.util.Collection;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;

import com.lmlasmo.gioscito.registration.DefaultPropertyCommonModule;
import com.lmlasmo.gioscito.schema.property.defaultoption.DefaultPropertyOptionParser;
import com.lmlasmo.gioscito.schema.property.defaultoption.DefaultPropertyOptionParserRegistry;
import com.lmlasmo.gioscito.schema.property.defaultoption.DefaultPropertyOptionValidator;
import com.lmlasmo.gioscito.schema.property.defaultoption.DefaultPropertyOptionValidatorRegistry;

import lombok.AllArgsConstructor;

@AllArgsConstructor
@Configuration
public class DefaultModuleConfiguration {
	
	@Bean
	@Primary
	public DefaultPropertyCommonModule defaultPropertyModule(DefaultPropertyOptionParserRegistry optionParserRegistry,
			DefaultPropertyOptionValidatorRegistry optionValidatorRegistry) {
		
		DefaultPropertyCommonModule module = new DefaultPropertyCommonModule();
		
		module.add(optionParserRegistry);
		module.add(optionValidatorRegistry);
		
		return module;
	}
	
	@Bean
	@Primary
	public DefaultPropertyOptionParserRegistry defaultPropertyOptionParserRegistry(Collection<DefaultPropertyOptionParser> parsers) {
		DefaultPropertyOptionParserRegistry registry = DefaultPropertyOptionParserRegistry.open();
		
		parsers.forEach(registry::add);
		
		return registry;
	}
	
	@Bean
	@Primary
	public DefaultPropertyOptionValidatorRegistry defaultPropertyOptionValidatorRegistry(Collection<DefaultPropertyOptionValidator> validators) {
		DefaultPropertyOptionValidatorRegistry registry = DefaultPropertyOptionValidatorRegistry.open();
		
		validators.forEach(registry::add);
		
		return registry;
	}
	
}
