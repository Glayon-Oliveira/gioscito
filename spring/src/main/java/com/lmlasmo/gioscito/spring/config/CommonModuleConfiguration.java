package com.lmlasmo.gioscito.spring.config;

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
import com.lmlasmo.gioscito.core.schema.compiler.parser.DefaultPropertyOptionParserRegistry;
import com.lmlasmo.gioscito.core.schema.compiler.parser.FieldParserRegistry;
import com.lmlasmo.gioscito.core.schema.compiler.parser.ResourceComponentParserRegistry;
import com.lmlasmo.gioscito.core.schema.compiler.postprocess.ComponentTransformerRegistry;
import com.lmlasmo.gioscito.core.schema.compiler.postprocess.ComponentValidatorRegistry;
import com.lmlasmo.gioscito.core.schema.compiler.postprocess.DefaultPropertyOptionValidatorRegistry;
import com.lmlasmo.gioscito.registration.CollectionAttributeCommonModule;
import com.lmlasmo.gioscito.registration.DefaultPropertyCommonModule;
import com.lmlasmo.gioscito.registration.FieldConstraintsCommonModule;
import com.lmlasmo.gioscito.registration.FieldPropertiesCommonModule;
import com.lmlasmo.gioscito.registration.FieldTypesCommonModule;
import com.lmlasmo.gioscito.registration.ResourcePropertiesCommonModule;
import com.lmlasmo.gioscito.registration.TemplateCommonModule;

import lombok.AllArgsConstructor;

@AllArgsConstructor
@Configuration("commonModuleConfig")
public class CommonModuleConfiguration {
	
	private FieldParserRegistry fieldParserRegistry;
	private ResourceComponentParserRegistry resourceComponentParserRegistry;
	private ComponentValidatorRegistry componentValidatorRegistry;
	private ComponentTransformerRegistry componentTransformerRegistry;
	
	private FieldContentParserFactoryRegistry contentParserFactoryRegistry;
	private FieldContentTransformerFactoryRegistry contentTransformerFactoryRegistry;
	private FieldContentValidatorFactoryRegistry contentValidatorFactoryRegistry;
	private AttributeContentFactoryRegistry attributeContentFactoryRegistry;
	
	private DefaultPropertyOptionParserRegistry optionParserRegistry;
	private DefaultPropertyOptionValidatorRegistry optionValidatorRegistry;
	
	private InterceptorFactoryRegistry interceptorFactoryRegistry;
	private DataValidatorFactoryRegistry dataValidatorFactoryRegistry;
	private HookFactoryRegistry hookFactoryRegistry;
	private FilterFactoryRegistry filterFactoryRegistry;
	
	private StepTemplateRegistry stepTemplateRegistry;
	private PipeStepExecutorFactoryRegistry pipeStepExecutorFactoryRegistry;
	
	@Bean
	public FieldTypesCommonModule typesModule() {
		FieldTypesCommonModule module = new FieldTypesCommonModule();
		
		module.add(fieldParserRegistry);
		module.add(componentValidatorRegistry);
		module.add(componentTransformerRegistry);
		module.add(contentParserFactoryRegistry);
		
		module.add(interceptorFactoryRegistry);
		module.add(dataValidatorFactoryRegistry);
		
		return module;
	}
	
	@Bean
	public FieldConstraintsCommonModule constraintsModule() {
		FieldConstraintsCommonModule module = new FieldConstraintsCommonModule();
		
		module.add(fieldParserRegistry);
		module.add(componentValidatorRegistry);
		module.add(componentTransformerRegistry);
		module.add(contentValidatorFactoryRegistry);
		module.add(dataValidatorFactoryRegistry);
		
		return module;
	}
	
	@Bean
	public FieldPropertiesCommonModule propertiesModule() {
		FieldPropertiesCommonModule module = new FieldPropertiesCommonModule();
		
		module.add(fieldParserRegistry);
		module.add(componentValidatorRegistry);
		module.add(componentTransformerRegistry);
		
		module.add(contentValidatorFactoryRegistry);
		module.add(contentTransformerFactoryRegistry);
		
		module.add(dataValidatorFactoryRegistry);
		module.add(interceptorFactoryRegistry);
		module.add(hookFactoryRegistry);
		
		return module;
	}
	
	@Bean
	public CollectionAttributeCommonModule collectionAttributeModule() {
		CollectionAttributeCommonModule module = new CollectionAttributeCommonModule();
		
		module.add(attributeContentFactoryRegistry);
		module.add(filterFactoryRegistry);
		
		return module;
	}
	
	@Bean
	public ResourcePropertiesCommonModule resourcePropertiesModule() {
		ResourcePropertiesCommonModule module = new ResourcePropertiesCommonModule();
		
		module.add(resourceComponentParserRegistry);
		module.add(componentValidatorRegistry);
		module.add(componentTransformerRegistry);
		
		return module;
	}
	
	@Bean
	public DefaultPropertyCommonModule defaultPropertyModule() {
		DefaultPropertyCommonModule module = new DefaultPropertyCommonModule();
		
		module.add(optionParserRegistry);
		module.add(optionValidatorRegistry);
		
		return module;
	}
	
	@Bean
	public TemplateCommonModule templateCommonModule() {
		TemplateCommonModule module = new TemplateCommonModule();
		
		module.add(stepTemplateRegistry);
		module.add(pipeStepExecutorFactoryRegistry);
		module.add(resourceComponentParserRegistry);
		module.add(componentValidatorRegistry);
		module.add(componentTransformerRegistry);
		
		return module;
	}
	
}
