package com.lmlasmo.gioscito.spring.config;

import java.util.Collection;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import com.lmlasmo.gioscito.core.flow.InterceptorFactoryRegistry;
import com.lmlasmo.gioscito.core.flow.PipeStepExecutorFactoryRegistry;
import com.lmlasmo.gioscito.core.flow.content.compiler.factory.AttributeContentFactoryRegistry;
import com.lmlasmo.gioscito.core.flow.content.compiler.factory.FieldContentParserFactoryRegistry;
import com.lmlasmo.gioscito.core.flow.content.compiler.factory.FieldContentTransformerFactoryRegistry;
import com.lmlasmo.gioscito.core.flow.content.compiler.factory.FieldContentValidatorFactoryRegistry;
import com.lmlasmo.gioscito.core.flow.data.HookFactoryRegistry;
import com.lmlasmo.gioscito.core.flow.data.validation.DataValidatorFactoryRegistry;
import com.lmlasmo.gioscito.core.flow.filter.FilterFactoryRegistry;
import com.lmlasmo.gioscito.core.schema.compiler.StepTemplateRegistry;
import com.lmlasmo.gioscito.core.schema.compiler.parser.DefaultPropertyOptionParser;
import com.lmlasmo.gioscito.core.schema.compiler.parser.DefaultPropertyOptionParserRegistry;
import com.lmlasmo.gioscito.core.schema.compiler.parser.FieldParserRegistry;
import com.lmlasmo.gioscito.core.schema.compiler.parser.ResourceComponentParserRegistry;
import com.lmlasmo.gioscito.core.schema.compiler.postprocess.ComponentTransformerRegistry;
import com.lmlasmo.gioscito.core.schema.compiler.postprocess.ComponentValidatorRegistry;
import com.lmlasmo.gioscito.core.schema.compiler.postprocess.DefaultPropertyOptionValidator;
import com.lmlasmo.gioscito.core.schema.compiler.postprocess.DefaultPropertyOptionValidatorRegistry;

import lombok.AllArgsConstructor;

@AllArgsConstructor
@Configuration
public class RegistryConfiguration {
	
	private Collection<RegistrationCustomizer> customizer;

	@Bean
	public FieldParserRegistry fieldParserRegistry() {
		FieldParserRegistry registry = FieldParserRegistry.open();
		
		customizer.forEach(rc -> rc.accept(registry));
		
		return registry;
	}
	
	@Bean
	public ResourceComponentParserRegistry resourceComponentParserRegistry() {
		ResourceComponentParserRegistry registry = ResourceComponentParserRegistry.open();
		
		customizer.forEach(rc -> rc.accept(registry));
		
		return registry;
	}
	
	@Bean
	public ComponentValidatorRegistry componentValidatorRegistry() {
		ComponentValidatorRegistry registry = ComponentValidatorRegistry.open();
		
		customizer.forEach(rc -> rc.accept(registry));
		
		return registry;
	}
	
	@Bean
	public ComponentTransformerRegistry componentTransformerRegistry() {
		ComponentTransformerRegistry registry = ComponentTransformerRegistry.open();
		
		customizer.forEach(rc -> rc.accept(registry));
		
		return registry;
	}
	
	@Bean
	public FieldContentParserFactoryRegistry contentParserFactoryRegistry() {

	    FieldContentParserFactoryRegistry registry = FieldContentParserFactoryRegistry.open();

	    customizer.forEach(rc -> rc.accept(registry));

	    return registry;
	}
	
	@Bean
	public FieldContentValidatorFactoryRegistry contentValidatorFactoryRegistry() {
	    FieldContentValidatorFactoryRegistry registry = FieldContentValidatorFactoryRegistry.open();

	    customizer.forEach(rc -> rc.accept(registry));

	    return registry;
	}

	@Bean
	public FieldContentTransformerFactoryRegistry contentTransformerFactoryRegistry() {
	    FieldContentTransformerFactoryRegistry registry = FieldContentTransformerFactoryRegistry.open();

	    customizer.forEach(rc -> rc.accept(registry));

	    return registry;
	}

	@Bean
	public AttributeContentFactoryRegistry resourceContentOperatorRegistry() {
	    AttributeContentFactoryRegistry registry = AttributeContentFactoryRegistry.open();

	    customizer.forEach(rc -> rc.accept(registry));

	    return registry;
	}
	
	@Bean
	public DefaultPropertyOptionParserRegistry defaultPropertyOptionParserRegistry(Collection<DefaultPropertyOptionParser> parsers) {
		DefaultPropertyOptionParserRegistry registry = DefaultPropertyOptionParserRegistry.open();
		
		parsers.forEach(registry::add);
		
		return registry;
	}
	
	@Bean
	public DefaultPropertyOptionValidatorRegistry defaultPropertyOptionValidatorRegistry(Collection<DefaultPropertyOptionValidator> validators) {
		DefaultPropertyOptionValidatorRegistry registry = DefaultPropertyOptionValidatorRegistry.open();
		
		validators.forEach(registry::add);
		
		return registry;
	}

	@Bean
	public FilterFactoryRegistry filterFactoryRegistry() {
	    FilterFactoryRegistry registry = FilterFactoryRegistry.open();

	    customizer.forEach(rc -> rc.accept(registry));

	    return registry;
	}

	@Bean
	public InterceptorFactoryRegistry interceptorFactoryRegistry() {
	    InterceptorFactoryRegistry registry = InterceptorFactoryRegistry.open();

	    customizer.forEach(rc -> rc.accept(registry));

	    return registry;
	}

	@Bean
	public DataValidatorFactoryRegistry dataValidatorFactoryRegistry() {
	    DataValidatorFactoryRegistry registry = DataValidatorFactoryRegistry.open();

	    customizer.forEach(rc -> rc.accept(registry));

	    return registry;
	}

	@Bean
	public HookFactoryRegistry hookFactoryRegistry() {
	    HookFactoryRegistry registry = HookFactoryRegistry.open();

	    customizer.forEach(rc -> rc.accept(registry));

	    return registry;
	}
	
	@Bean
	public StepTemplateRegistry stepTemplateRegistry() {
		StepTemplateRegistry registry = StepTemplateRegistry.open();
		
		customizer.forEach(rc -> rc.accept(registry));
		
		return registry;
	}
	
	@Bean
	public PipeStepExecutorFactoryRegistry stepExecutorFactoryRegistry() {
		PipeStepExecutorFactoryRegistry registry = PipeStepExecutorFactoryRegistry.open();
		
		customizer.forEach(rc -> rc.accept(registry));
		
		return registry;
	}
	
}
