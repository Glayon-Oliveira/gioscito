package com.lmlasmo.gioscito.spring.config;

import java.util.Set;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import com.lmlasmo.gioscito.core.flow.CollectionOperationExecutorMap;
import com.lmlasmo.gioscito.core.flow.CollectionOperationExecutorMapBuilder;
import com.lmlasmo.gioscito.core.flow.CollectionOperationHandlerAssembler;
import com.lmlasmo.gioscito.core.flow.CollectionOperationHandlerAssemblerBuilder;
import com.lmlasmo.gioscito.core.flow.content.CollectionContentProcessorMap;
import com.lmlasmo.gioscito.core.flow.content.compiler.CollectionContentProcessorGenerator;
import com.lmlasmo.gioscito.core.flow.content.compiler.CollectionContentProcessorGeneratorBuilder;
import com.lmlasmo.gioscito.core.flow.content.compiler.factory.AttributeContentFactoryRegistry;
import com.lmlasmo.gioscito.core.flow.content.compiler.factory.FieldContentParserFactoryRegistry;
import com.lmlasmo.gioscito.core.flow.content.compiler.factory.FieldContentTransformerFactoryRegistry;
import com.lmlasmo.gioscito.core.flow.content.compiler.factory.FieldContentValidatorFactoryRegistry;
import com.lmlasmo.gioscito.core.flow.crud.hook.HookFactoryRegistry;
import com.lmlasmo.gioscito.core.flow.crud.interceptor.InterceptorFactoryRegistry;
import com.lmlasmo.gioscito.core.flow.data.CRUDRepository;
import com.lmlasmo.gioscito.core.flow.data.PsQueryProducerAssembler;
import com.lmlasmo.gioscito.core.flow.data.PsQueryProducerAssemblerBuilder;
import com.lmlasmo.gioscito.core.flow.data.validation.CollectionDataValidatorAssembler;
import com.lmlasmo.gioscito.core.flow.data.validation.CollectionDataValidatorAssemblerBuilder;
import com.lmlasmo.gioscito.core.flow.data.validation.DataValidatorFactoryRegistry;
import com.lmlasmo.gioscito.core.flow.filter.FilterFactoryRegistry;
import com.lmlasmo.gioscito.core.schema.FullSchema;
import com.lmlasmo.gioscito.core.schema.SystemField;

import lombok.AllArgsConstructor;

@AllArgsConstructor
@Configuration
public class SchemaPipelineConfiguration {
	
	private FieldContentParserFactoryRegistry fieldParserFactoryRegistry;
	private FieldContentTransformerFactoryRegistry fieldTransformerFactoryRegistry;
	private FieldContentValidatorFactoryRegistry fieldValidatorFactoryRegistry;
	private AttributeContentFactoryRegistry attributeContentFactoryRegistry;

	private InterceptorFactoryRegistry interceptorFactoryRegistry;
	private DataValidatorFactoryRegistry dataValidatorFactoryRegistry;
	private HookFactoryRegistry hookFactoryRegistry;
	private FilterFactoryRegistry filterFactoryRegistry;
	
	@Bean
	public CollectionContentProcessorGenerator processorGenerator() {
		CollectionContentProcessorGeneratorBuilder builder = CollectionContentProcessorGeneratorBuilder.newInstance();
		
		builder.with(fieldParserFactoryRegistry);
		builder.with(fieldValidatorFactoryRegistry);
		builder.with(fieldTransformerFactoryRegistry);
		builder.with(attributeContentFactoryRegistry);
		
		return builder.build();
	}
	
	@Bean
	public CollectionContentProcessorMap processorMap(FullSchema fullSchema, CollectionContentProcessorGenerator generator) {
		return generator.generate(fullSchema);  
	}
	
	@Bean
	public PsQueryProducerAssembler psqueryProducerMap(FullSchema schema, Set<SystemField> systemFields) {
		PsQueryProducerAssemblerBuilder builder = PsQueryProducerAssemblerBuilder.newInstance()
				.with(systemFields);
		
		builder.with(fieldParserFactoryRegistry);
				
		return builder.build();
	}
	
	@Bean
	public CollectionDataValidatorAssembler dataValidatorAssembler() {
		CollectionDataValidatorAssemblerBuilder builder = CollectionDataValidatorAssemblerBuilder.newInstance();
		
		builder.with(dataValidatorFactoryRegistry);
		
		return builder.build();
	}
	
	@Bean
	public CollectionOperationHandlerAssembler operationHandlerAssembler(CollectionContentProcessorMap processorMap,
			CollectionDataValidatorAssembler dataValidatorAssembler) {
		
		CollectionOperationHandlerAssemblerBuilder builder = CollectionOperationHandlerAssemblerBuilder.newInstance()
				.with(dataValidatorAssembler)
				.with(processorMap);
		
		builder.with(interceptorFactoryRegistry);
		builder.with(hookFactoryRegistry);
		
		return builder.build();
	}

	@Bean
	public CollectionOperationExecutorMap operationExecutorMap(FullSchema fullSchema, CRUDRepository repository,
			CollectionOperationHandlerAssembler operationAssembler,
			PsQueryProducerAssembler queryAssembler) {
		
		CollectionOperationExecutorMapBuilder builder = CollectionOperationExecutorMapBuilder.newInstance()
				.with(operationAssembler)
				.with(queryAssembler);
		
		builder.with(filterFactoryRegistry);
		
		return builder.build(fullSchema, repository);
	}
	
}
