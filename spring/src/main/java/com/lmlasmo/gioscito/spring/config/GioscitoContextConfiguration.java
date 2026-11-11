package com.lmlasmo.gioscito.spring.config;

import java.util.Set;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import com.lmlasmo.gioscito.core.GioscitoContext;
import com.lmlasmo.gioscito.core.GioscitoContext.Configurer;
import com.lmlasmo.gioscito.core.flow.content.compiler.factory.AttributeContentFactoryRegistry;
import com.lmlasmo.gioscito.core.flow.content.compiler.factory.FieldContentParserFactoryRegistry;
import com.lmlasmo.gioscito.core.flow.content.compiler.factory.FieldContentTransformerFactoryRegistry;
import com.lmlasmo.gioscito.core.flow.content.compiler.factory.FieldContentValidatorFactoryRegistry;
import com.lmlasmo.gioscito.core.flow.crud.hook.HookFactoryRegistry;
import com.lmlasmo.gioscito.core.flow.crud.interceptor.InterceptorFactoryRegistry;
import com.lmlasmo.gioscito.core.flow.data.CRUDRepository;
import com.lmlasmo.gioscito.core.flow.data.validation.DataValidatorFactoryRegistry;
import com.lmlasmo.gioscito.core.flow.filter.FilterFactoryRegistry;
import com.lmlasmo.gioscito.core.schema.CollectionReservedFieldNames;
import com.lmlasmo.gioscito.core.schema.compiler.parser.DefaultPropertyOptionParserRegistry;
import com.lmlasmo.gioscito.core.schema.compiler.parser.FieldParserRegistry;
import com.lmlasmo.gioscito.core.schema.compiler.parser.ResourceComponentParserRegistry;
import com.lmlasmo.gioscito.core.schema.compiler.postprocess.ComponentTransformerRegistry;
import com.lmlasmo.gioscito.core.schema.compiler.postprocess.ComponentValidatorRegistry;
import com.lmlasmo.gioscito.core.schema.compiler.postprocess.DefaultPropertyOptionValidatorRegistry;
import com.lmlasmo.gioscito.core.util.AbstractRegistration;

import lombok.AllArgsConstructor;

@Configuration
@AllArgsConstructor
public class GioscitoContextConfiguration {
	
	private FieldParserRegistry fieldParserRegistry = FieldParserRegistry.open();
	private ResourceComponentParserRegistry resourceParserRegistry;
	private ComponentValidatorRegistry componentValidatorRegistry;
	private ComponentTransformerRegistry componentTransformerRegistry;
	
	private FieldContentParserFactoryRegistry fieldContentParserFactoryRegistry;
	private FieldContentValidatorFactoryRegistry fieldContentValidatorFactoryRegistry;
	private FieldContentTransformerFactoryRegistry fieldContentTransformerFactoryRegistry;
	private AttributeContentFactoryRegistry attributeContentFactoryRegistry;
	
	private DefaultPropertyOptionParserRegistry optionParserRegistry;
	private DefaultPropertyOptionValidatorRegistry optionValidatorRegistry;
	
	private FilterFactoryRegistry filterFactoryRegistry;
	private InterceptorFactoryRegistry interceptorFactoryRegistry;
	private DataValidatorFactoryRegistry dataValidatorFactoryRegistry;
	private HookFactoryRegistry hookFactoryRegistry = HookFactoryRegistry.open();
	
	private Set<?extends AbstractRegistration> registrations;
	
	private CollectionReservedFieldNames reservedFields;

	private CRUDRepository repository;

	@Bean
	public GioscitoContext gioscitoContext(Set<GioscitoContextConfigurerCustomizer> customizers) {
		Configurer configurer = Configurer.newInstance(repository);
		
		customizers.forEach(c -> c.accept(configurer));
		
		return configurer.withRegistry(fieldParserRegistry)
			.withRegistry(resourceParserRegistry)
			.withRegistry(componentValidatorRegistry)
			.withRegistry(componentTransformerRegistry)
			.withRegistry(fieldContentParserFactoryRegistry)
			.withRegistry(fieldContentValidatorFactoryRegistry)
			.withRegistry(fieldContentTransformerFactoryRegistry)
			.withRegistry(attributeContentFactoryRegistry)
			.withRegistry(optionParserRegistry)
			.withRegistry(optionValidatorRegistry)
			.withRegistry(filterFactoryRegistry)
			.withRegistry(interceptorFactoryRegistry)
			.withRegistry(dataValidatorFactoryRegistry)
			.withRegistry(hookFactoryRegistry)
			.withRegistrations(registrations)
			.withCollectionReservedFieldNames(reservedFields)
			.configure();
	}
	
}
