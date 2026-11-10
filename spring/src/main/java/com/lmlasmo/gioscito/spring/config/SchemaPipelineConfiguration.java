package com.lmlasmo.gioscito.spring.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import com.lmlasmo.gioscito.core.GioscitoContext;
import com.lmlasmo.gioscito.core.flow.CollectionOperationExecutorAssembler;
import com.lmlasmo.gioscito.core.flow.CollectionOperationExecutorMap;
import com.lmlasmo.gioscito.core.schema.FullSchema;

import lombok.AllArgsConstructor;

@AllArgsConstructor
@Configuration
public class SchemaPipelineConfiguration {
	
	@Bean
	public CollectionOperationExecutorAssembler collectionOperationExecutorAssembler(GioscitoContext context) {
		return new CollectionOperationExecutorAssembler(context);
	}

	@Bean
	public CollectionOperationExecutorMap operationExecutorMap(CollectionOperationExecutorAssembler assembler,
			FullSchema fullSchema) {
		
		return assembler.assembler(fullSchema); 
	}
	
}
