package com.lmlasmo.gioscito.spring.resources;

import static com.lmlasmo.gioscito.spring.publisher.SpringReactiveSingler.INPUT_METADATA;

import java.util.List;
import java.util.Map;
import java.util.Set;

import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.web.reactive.function.server.RequestPredicate;
import org.springframework.web.reactive.function.server.RequestPredicates;
import org.springframework.web.reactive.function.server.RouterFunction;
import org.springframework.web.reactive.function.server.RouterFunctions;
import org.springframework.web.reactive.function.server.ServerRequest;
import org.springframework.web.reactive.function.server.ServerResponse;

import com.lmlasmo.gioscito.core.flow.InputMetadata;
import com.lmlasmo.gioscito.core.flow.PipeExecutor;
import com.lmlasmo.gioscito.core.flow.ReactivePublisher;
import com.lmlasmo.gioscito.core.flow.ReactiveSingler;
import com.lmlasmo.gioscito.core.flow.content.Content;
import com.lmlasmo.gioscito.core.flow.content.ContentDefinition;
import com.lmlasmo.gioscito.core.flow.content.update.UpdateContent;
import com.lmlasmo.gioscito.core.schema.PipeInput;
import com.lmlasmo.gioscito.core.schema.PipeInput.Body;
import com.lmlasmo.gioscito.core.schema.PipeInput.BodyType;
import com.lmlasmo.gioscito.core.schema.PipeInput.Param;
import com.lmlasmo.gioscito.core.schema.PipeSchema;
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

	@NonNull private PipeExecutor executor;
		
	@SuppressWarnings("unchecked")
	public RouterFunction<ServerResponse> handle() {
		PipeSchema pipe = executor.getPipe();
		PipeInput input = pipe.getInput();
		boolean defined = input.isDefined();
		Body body = input.getBody();
		
		String pathPattern = String.join("/", pipe.getCommand());
		
		RequestPredicate predicate = RequestPredicates.method(HttpMethod.valueOf(pipe.getMethod()))
				.and(RequestPredicates.path(pathPattern));
		
		if(defined) {
			if(body != null) {
				predicate = predicate.and(RequestPredicates.accept(MediaType.APPLICATION_JSON));
			}
			
			if(!input.getHeaders().isEmpty()) {
				Set<String> headers = input.getHeaders(); 
				
				predicate = predicate.and(RequestPredicates.headers(h -> 
					headers.stream()
					.anyMatch(s -> h.asHttpHeaders().containsHeader(pathPattern))
					));
			}
			
			if(!input.getParams().stream().anyMatch(Param::isRequired)) {
				for(Param param: input.getParams()) {
					if(!param.isRequired()) {
						continue;
					}
					
					predicate = predicate.and(RequestPredicates.queryParam(param.getName(), s -> true));
				}
			}
		}
		
		return RouterFunctions.route(predicate, req -> {
			InputMetadata inputMetadata = inputMetadata(req);
			
			ReactiveSingler<? extends ContentDefinition> singler = new SpringReactiveSingler<>();
			
			if(body != null && body.getType() == BodyType.NORMAL) {
				singler = req.bodyToMono(MAP_TYPE)
						.map(Content::new)
						.as(SpringReactiveSingler::new);
			}else if(body != null) {
				singler = req.bodyToMono(UPDATE_TYPE)
						.as(SpringReactiveSingler::new);
			}
			
			ReactivePublisher<? extends ContentDefinition> result = executor.exec(singler);
			
			if(result instanceof SpringReactiveSingler<?>) {
				Mono<ContentDefinition> mono = ((SpringReactiveSingler<ContentDefinition>) result)
						.getMono()
						.contextWrite(ctx -> ctx.put(INPUT_METADATA, inputMetadata));
				
				return ServerResponse.ok().body(mono, CONTENT_TYPE_REFERENCE);
			}else if(result instanceof SpringReactiveStream<?>) {
				Flux<? extends ContentDefinition> flux = ((SpringReactiveStream<? extends ContentDefinition>) result)
						.getFlux()
						.contextWrite(ctx -> ctx.put(INPUT_METADATA, inputMetadata));
				
				
				
				return ServerResponse.ok()
						.body(flux, CONTENT_TYPE_REFERENCE);
			}else {
				throw new IllegalStateException();
			}
		});
	}
	
	private InputMetadata inputMetadata(ServerRequest req) {
		String path = req.path();
		
		if(path.startsWith("/")) {
			path = path.substring(1);
		}else if(path.endsWith("/")) {
			path = path.substring(0, path.length()-1);
		}
		
		List<String> parts = List.of(path.split("/"));
		String method = req.method().name();
		Map<String, String> headers = req.headers().asHttpHeaders().toSingleValueMap();
		Map<String, String> params = req.queryParams().toSingleValueMap();
		
		return new InputMetadata(parts, method, params, headers);
	}
	
}
