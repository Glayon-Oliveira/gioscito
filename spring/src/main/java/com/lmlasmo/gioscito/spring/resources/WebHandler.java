package com.lmlasmo.gioscito.spring.resources;

import static com.lmlasmo.gioscito.spring.publisher.SpringReactiveSingler.INPUT_METADATA;

import java.util.Map;

import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.MediaType;
import org.springframework.web.reactive.function.server.RequestPredicate;
import org.springframework.web.reactive.function.server.RequestPredicates;
import org.springframework.web.reactive.function.server.RouterFunction;
import org.springframework.web.reactive.function.server.RouterFunctions;
import org.springframework.web.reactive.function.server.ServerRequest;
import org.springframework.web.reactive.function.server.ServerResponse;

import com.lmlasmo.gioscito.core.content.Content;
import com.lmlasmo.gioscito.core.flow.CollectionOperationExecutor;
import com.lmlasmo.gioscito.core.flow.InputMetadata;
import com.lmlasmo.gioscito.core.flow.crud.update.UpdateContent;
import com.lmlasmo.gioscito.core.flow.publisher.ReactiveSingler;
import com.lmlasmo.gioscito.core.flow.publisher.ReactiveStream;
import com.lmlasmo.gioscito.spring.publisher.SpringReactiveSingler;
import com.lmlasmo.gioscito.spring.publisher.SpringReactiveStream;

import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

@RequiredArgsConstructor
public class WebHandler {
	
	private static final ParameterizedTypeReference<Content> CONTENT_TYPE_REFERENCE = new ParameterizedTypeReference<>() {};
	private static final ParameterizedTypeReference<UpdateContent> UPDATE_TYPE = new ParameterizedTypeReference<>() {};
	private static final ParameterizedTypeReference<Map<String, Object>> MAP_TYPE = new ParameterizedTypeReference<>() {};

	@NonNull private String collectionName;
	@NonNull private CollectionOperationExecutor operationExecutor;
		
	public RouterFunction<ServerResponse> handle() {
		return  create()
				.and(update())
				.and(updateById())
				.and(find())
				.and(findById())
				.and(delete())
				.and(deleteById());
	}
	
	private RouterFunction<ServerResponse> create() {
		RequestPredicate predicate = RequestPredicates.POST("/"+collectionName)
				.and(RequestPredicates.accept(MediaType.APPLICATION_JSON));
		
		return RouterFunctions.route(predicate, req -> {
					InputMetadata inputMetadata = inputMetadata(req);
			
					ReactiveSingler<Content> singler = req.bodyToMono(MAP_TYPE)
							.map(Content::new)
							.as(SpringReactiveSingler::new)
							.as(operationExecutor::create);
					
					Mono<Content> mono = ((SpringReactiveSingler<Content>) singler)
							.getMono()
							.contextWrite(ctx -> ctx.put(INPUT_METADATA, inputMetadata));
					 
					 return ServerResponse.status(201)
							 .body(mono, CONTENT_TYPE_REFERENCE);
				});
	}
	
	private <T> RouterFunction<ServerResponse> update() {
		RequestPredicate predicate = RequestPredicates.PUT("/"+collectionName)
				.and(RequestPredicates.accept(MediaType.APPLICATION_JSON));
		
		return RouterFunctions.route(predicate, req -> {
					InputMetadata inputMetadata = inputMetadata(req);
					
					ReactiveSingler<Long> singler = req.bodyToMono(UPDATE_TYPE)
							.as(SpringReactiveSingler::new)
							.as(operationExecutor::update);
					
					Mono<Long> mono = ((SpringReactiveSingler<Long>) singler)
							.getMono()
							.contextWrite(ctx -> ctx.put(INPUT_METADATA, inputMetadata));
					 
					return mono.then(ServerResponse.noContent().build());
				});
	}
	
	private RouterFunction<ServerResponse> updateById() {
		RequestPredicate predicate = RequestPredicates.PUT("/"+collectionName+"/{id}")
				.and(RequestPredicates.accept(MediaType.APPLICATION_JSON));
		
		return RouterFunctions.route(predicate, req -> {
					InputMetadata inputMetadata = inputMetadata(req);
					
					String id = req.pathVariable("id");
					
					ReactiveSingler<Content> singler = req.bodyToMono(UPDATE_TYPE)
							.as(SpringReactiveSingler::new)
							.as(a -> operationExecutor.updateById(id, a));
					
					Mono<Content> mono = ((SpringReactiveSingler<Content>) singler)
							.getMono()
							.contextWrite(ctx -> ctx.put(INPUT_METADATA, inputMetadata));
					 
					 return ServerResponse.ok()
							 .body(mono, CONTENT_TYPE_REFERENCE);
				});
	}
	
	private RouterFunction<ServerResponse> delete() {
		RequestPredicate predicate = RequestPredicates.DELETE("/"+collectionName);
		
		return RouterFunctions.route(predicate, req -> {
					InputMetadata inputMetadata = inputMetadata(req);
					
					ReactiveSingler<Long> singler = SpringReactiveSingler.empty()
							.as(operationExecutor::delete);
					
					Mono<Long> mono = ((SpringReactiveSingler<Long>) singler)
							.getMono()
							.contextWrite(ctx -> ctx.put(INPUT_METADATA, inputMetadata));
					
					return mono.then(ServerResponse.noContent().build());
				});
	}
	
	private RouterFunction<ServerResponse> deleteById() {
		RequestPredicate predicate = RequestPredicates.DELETE("/"+collectionName+"/{id}");
		
		return RouterFunctions.route(predicate, req -> {
					InputMetadata inputMetadata = inputMetadata(req);
					String id = req.pathVariable("id");
					
					ReactiveSingler<Long> singler = SpringReactiveSingler.just(id)
							.as(operationExecutor::deleteById);
					
					Mono<Long> mono = ((SpringReactiveSingler<Long>) singler)
							.getMono()
							.contextWrite(ctx -> ctx.put(INPUT_METADATA, inputMetadata));
					
					return mono.then(ServerResponse.noContent().build());
				});
	}
	
	private RouterFunction<ServerResponse> find() {
		RequestPredicate predicate = RequestPredicates.GET("/"+collectionName);
		
		return RouterFunctions.route(predicate, req -> {
					InputMetadata inputMetadata = inputMetadata(req);
					
					ReactiveStream<Content> stream = SpringReactiveSingler.empty()
							.toStream(operationExecutor::find);
					
					Flux<Content> flux = ((SpringReactiveStream<Content>) stream)
							.getFlux()
							.contextWrite(ctx -> ctx.put(INPUT_METADATA, inputMetadata));
					
					return ServerResponse.ok()
							.body(flux, CONTENT_TYPE_REFERENCE);
				});
	}
	
	private RouterFunction<ServerResponse> findById() {
		RequestPredicate predicate = RequestPredicates.GET("/"+collectionName+"/{id}");
		
		return RouterFunctions.route(predicate, req -> {
					InputMetadata inputMetadata = inputMetadata(req);
					String id = req.pathVariable("id");
					
					ReactiveSingler<Content> singler = SpringReactiveSingler.just(id)
							.as(operationExecutor::findById);
					
					Mono<Content> mono = ((SpringReactiveSingler<Content>) singler)
							.getMono()
							.contextWrite(ctx -> ctx.put(INPUT_METADATA, inputMetadata));
					
					return mono.flatMap(c ->
						ServerResponse.ok()
						.bodyValue(c, CONTENT_TYPE_REFERENCE)
					)
					.switchIfEmpty(ServerResponse.notFound().build());
				});
	}
	
	private InputMetadata inputMetadata(ServerRequest req) {
		Map<String, String> headers = req.headers().asHttpHeaders().toSingleValueMap();
		Map<String, String> params = req.queryParams().toSingleValueMap();
		
		return new InputMetadata(params, headers);
	}
	
}
