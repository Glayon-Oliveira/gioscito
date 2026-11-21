package com.lmlasmo.gioscito.spring.resources;

import java.util.Objects;

import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatusCode;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;
import org.springframework.web.server.WebFilter;
import org.springframework.web.server.WebFilterChain;

import com.lmlasmo.gioscito.core.flow.OutputMetadata;
import com.lmlasmo.gioscito.spring.publisher.SpringReactiveSingler;

import reactor.core.publisher.Mono;

@Component
public class OutputWebFilter implements WebFilter {

	@Override
	public Mono<Void> filter(ServerWebExchange exchange, WebFilterChain chain) {
		OutputMetadata metadata = new OutputMetadata();
		
		exchange.getResponse().beforeCommit(() -> {
			return Mono.deferContextual(ctx -> {
				HttpHeaders headers = exchange.getResponse().getHeaders();
				
				metadata.getHeaders().forEach((n, v) -> headers.add(n, Objects.toString(v)));
				
				exchange.getResponse().setStatusCode(HttpStatusCode.valueOf(metadata.getStatus()));
				
				return Mono.empty();
			});
		});
		
		return chain.filter(exchange)
				.contextWrite(wctx -> wctx.put(SpringReactiveSingler.OUTPUT_METADATA, metadata));
	}

}
