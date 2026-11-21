package com.lmlasmo.gioscito.spring.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import com.lmlasmo.gioscito.core.GioscitoContext;
import com.lmlasmo.gioscito.core.flow.PipeExecutorAssembler;
import com.lmlasmo.gioscito.core.flow.PipeExecutorMap;
import com.lmlasmo.gioscito.core.schema.FullSchema;

@Configuration
public class PipeConfiguration {

	@Bean
	public PipeExecutorMap pipeExecutorMap(GioscitoContext context, FullSchema schema) {
		PipeExecutorAssembler assembler = new PipeExecutorAssembler(context);
		
		return assembler.assembler(schema);
	}
	
}
