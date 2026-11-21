package com.lmlasmo.gioscito.spring.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.reactive.function.server.RouterFunction;
import org.springframework.web.reactive.function.server.RouterFunctions;
import org.springframework.web.reactive.function.server.ServerResponse;

import com.lmlasmo.gioscito.core.flow.PipeExecutorMap;
import com.lmlasmo.gioscito.core.schema.FullSchema;
import com.lmlasmo.gioscito.spring.resources.WebHandler;

import lombok.AllArgsConstructor;

@AllArgsConstructor
@Configuration
public class ResourceHandlerConfiguration {
	
	private PipeExecutorMap executorMap;
	
	@Bean
	public RouterFunction<ServerResponse> handler(FullSchema schema) {
		return executorMap.values()
			.stream()
			.map(WebHandler::new)
			.map(WebHandler::handle)
			.reduce(RouterFunction::and)
			.orElse(RouterFunctions.route().GET("/", request -> ServerResponse.ok().build()).build());
	}
	
}
