package com.lmlasmo.gioscito.spring.resources.advice;

import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;
import org.springframework.web.server.WebExceptionHandler;

import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import reactor.core.publisher.Mono;

@RequiredArgsConstructor
@Component
@Order(Ordered.HIGHEST_PRECEDENCE)
public class ExceptionHandler implements WebExceptionHandler {

	@NonNull
	private AdviceExceptionHandlerAdapter exceptionHandler;
	
	@Override
	public Mono<Void> handle(ServerWebExchange exchange, Throwable ex) {
		return exceptionHandler.handle(exchange, ex);
	}

}
