package com.lmlasmo.gioscito.spring.resources.advice;

import java.util.List;

import org.springframework.context.ApplicationContext;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.HandlerResult;
import org.springframework.web.reactive.HandlerResultHandler;
import org.springframework.web.reactive.result.method.annotation.RequestMappingHandlerAdapter;
import org.springframework.web.server.ServerWebExchange;

import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import reactor.core.publisher.Mono;

@RequiredArgsConstructor
@Component
public class AdviceExceptionHandlerAdapter {

	@NonNull
	private ApplicationContext context;
	
	@NonNull
	private RequestMappingHandlerAdapter adapter;
	
	@NonNull
	private List<HandlerResultHandler> handlers;
	
	public Mono<Void> handle(ServerWebExchange exchange, Throwable th) {
		return adapter.handleError(exchange, th)
				.flatMap(r -> resolve(exchange, r));
	}
	
	private Mono<Void> resolve(ServerWebExchange exchange, HandlerResult result) {
		for(HandlerResultHandler handler: handlers) {
			if(handler.supports(result)) {
				return handler.handleResult(exchange, result);
			}
		}
		
		return Mono.empty();
	}

}
