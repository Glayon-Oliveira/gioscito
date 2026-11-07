package com.lmlasmo.gioscito.spring.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import com.lmlasmo.gioscito.core.flow.content.compiler.factory.AttributeContentFactoryRegistry;
import com.lmlasmo.gioscito.core.flow.content.compiler.factory.FieldContentParserFactoryRegistry;
import com.lmlasmo.gioscito.core.flow.content.compiler.factory.FieldContentTransformerFactoryRegistry;
import com.lmlasmo.gioscito.core.flow.content.compiler.factory.FieldContentValidatorFactoryRegistry;
import com.lmlasmo.gioscito.core.flow.crud.hook.HookFactoryRegistry;
import com.lmlasmo.gioscito.core.flow.crud.interceptor.InterceptorFactoryRegistry;
import com.lmlasmo.gioscito.core.flow.data.CRUDRepository;
import com.lmlasmo.gioscito.core.flow.data.validation.DataValidatorFactoryRegistry;
import com.lmlasmo.gioscito.core.flow.filter.FilterFactoryRegistry;
import com.lmlasmo.gioscito.core.schema.compiler.parser.FieldParserRegistry;
import com.lmlasmo.gioscito.core.schema.compiler.parser.ResourceComponentParserRegistry;
import com.lmlasmo.gioscito.core.schema.compiler.postprocess.ComponentTransformerRegistry;
import com.lmlasmo.gioscito.core.schema.compiler.postprocess.ComponentValidatorRegistry;
import com.lmlasmo.gioscito.registration.FlowBasicCollectionAttributeModule;
import com.lmlasmo.gioscito.registration.FlowBasicFieldConstraintsModule;
import com.lmlasmo.gioscito.registration.FlowBasicFieldPropertiesModule;
import com.lmlasmo.gioscito.registration.FlowBasicFieldTypesModule;
import com.lmlasmo.gioscito.registration.FlowBasicResourcePropertiesModule;

import lombok.AllArgsConstructor;

@AllArgsConstructor
@Configuration("basicRegistrationConfig")
public class BasicRegistrationConfiguration {
	
	private CRUDRepository repository;
	
	private FieldParserRegistry fieldParserRegistry;
	private ResourceComponentParserRegistry resourceComponentParserRegistry;
	private ComponentValidatorRegistry componentValidatorRegistry;
	private ComponentTransformerRegistry componentTransformerRegistry;
	
	private FieldContentParserFactoryRegistry contentParserFactoryRegistry;
	private FieldContentTransformerFactoryRegistry contentTransformerFactoryRegistry;
	private FieldContentValidatorFactoryRegistry contentValidatorFactoryRegistry;
	private AttributeContentFactoryRegistry attributeContentFactoryRegistry;
	
	private InterceptorFactoryRegistry interceptorFactoryRegistry;
	private DataValidatorFactoryRegistry dataValidatorFactoryRegistry;
	private HookFactoryRegistry hookFactoryRegistry;
	private FilterFactoryRegistry filterFactoryRegistry;
	
	@Bean
	public FlowBasicFieldTypesModule typesModule() {
		FlowBasicFieldTypesModule module = new FlowBasicFieldTypesModule();
		
		module.add(fieldParserRegistry);
		module.add(componentValidatorRegistry);
		module.add(componentTransformerRegistry);
		module.add(contentParserFactoryRegistry);
		
		module.add(interceptorFactoryRegistry);
		module.add(dataValidatorFactoryRegistry);
		module.add(repository);
		
		return module;
	}
	
	@Bean
	public FlowBasicFieldConstraintsModule constraintsModule() {
		FlowBasicFieldConstraintsModule module = new FlowBasicFieldConstraintsModule();
		
		module.add(fieldParserRegistry);
		module.add(componentValidatorRegistry);
		module.add(componentTransformerRegistry);
		module.add(contentValidatorFactoryRegistry);
		module.add(dataValidatorFactoryRegistry);
		module.add(repository);
		
		return module;
	}
	
	@Bean
	public FlowBasicFieldPropertiesModule propertiesModule() {
		FlowBasicFieldPropertiesModule module = new FlowBasicFieldPropertiesModule();
		
		module.add(fieldParserRegistry);
		module.add(componentValidatorRegistry);
		module.add(componentTransformerRegistry);
		
		module.add(contentValidatorFactoryRegistry);
		module.add(contentTransformerFactoryRegistry);
		
		module.add(dataValidatorFactoryRegistry);
		module.add(interceptorFactoryRegistry);
		module.add(hookFactoryRegistry);
		module.add(repository);
		
		return module;
	}
	
	@Bean
	public FlowBasicCollectionAttributeModule collectionAttributeModule() {
		FlowBasicCollectionAttributeModule module = new FlowBasicCollectionAttributeModule();
		
		module.add(attributeContentFactoryRegistry);
		module.add(filterFactoryRegistry);
		module.add(repository);
		
		return module;
	}
	
	@Bean
	public FlowBasicResourcePropertiesModule resourcePropertiesModule() {
		FlowBasicResourcePropertiesModule module = new FlowBasicResourcePropertiesModule();
		
		module.add(resourceComponentParserRegistry);
		module.add(componentValidatorRegistry);
		module.add(componentTransformerRegistry);
		
		return module;
	}
	
}
