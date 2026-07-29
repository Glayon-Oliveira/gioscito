package com.lmlasmo.gioscito.spring.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.reactive.function.server.RouterFunction;
import org.springframework.web.reactive.function.server.RouterFunctions;
import org.springframework.web.reactive.function.server.ServerResponse;

import com.lmlasmo.gioscito.core.flow.CollectionOperationExecutor;
import com.lmlasmo.gioscito.core.flow.CollectionOperationExecutorMap;
import com.lmlasmo.gioscito.core.schema.model.CollectionSchema;
import com.lmlasmo.gioscito.core.schema.model.FullSchema;
import com.lmlasmo.gioscito.spring.resources.WebHandler;

import lombok.AllArgsConstructor;

@AllArgsConstructor
@Configuration
public class ResourceHandlerConfiguration {
	
	private CollectionOperationExecutorMap collectionOperationExecutorMap;
	
	@Bean
	public RouterFunction<ServerResponse> handler(FullSchema schema) {
		return schema.getCollections()
				.stream()
				.map(c -> assemble(c, schema))
				.map(WebHandler::handle)
				.reduce(RouterFunction::and)
				.orElse(RouterFunctions.route().GET("/", request -> ServerResponse.ok().build()).build());
	}
	
	private WebHandler assemble(CollectionSchema collection, FullSchema schema) {
		String collectionName = collection.getName();
		
		CollectionOperationExecutor executor = collectionOperationExecutorMap.get(collectionName);
		
		return new WebHandler(collectionName, executor);
	}
	
}
