package com.lmlasmo.gioscito.core.flow.crud;

import java.util.Set;

import com.lmlasmo.gioscito.core.content.Content;
import com.lmlasmo.gioscito.core.flow.crud.hook.OnFind;
import com.lmlasmo.gioscito.core.flow.crud.interceptor.InputInterceptor;
import com.lmlasmo.gioscito.core.flow.crud.interceptor.OutputInterceptor;
import com.lmlasmo.gioscito.core.flow.data.CRUDRepository;
import com.lmlasmo.gioscito.core.flow.data.PsQuery;
import com.lmlasmo.gioscito.core.flow.publisher.ReactiveSingler;
import com.lmlasmo.gioscito.core.flow.publisher.ReactiveSingler.SinglerContextBuilder;
import com.lmlasmo.gioscito.core.flow.publisher.ReactiveStream;

import lombok.Getter;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
public class FindHandler {

	@NonNull @Getter
	private String collectionName;
	
	@NonNull private Set<InputInterceptor> inputInterceptors;
	@NonNull private Set<OutputInterceptor> outputInterceptors;
	@NonNull private Set<OnFind> onFinds;
	@NonNull private CRUDRepository repository;
	
	public ReactiveStream<Content> find(ReactiveSingler<Void> singler) {
		SinglerContextBuilder builder = singler.getBuilder();
		
		return singler.toStream(s -> {
			return builder.context(ctx -> {
				PsQuery query = (PsQuery) ctx.get("query");
				
				return s.as(this::inputIntecept)
						.then(builder.build(query));
			})
			.flatMapMany(q -> repository.find(collectionName, q))
			.as(this::onFind)
			.as(this::outputIntecept);
		});
	}
	
	public ReactiveSingler<Content> findById(ReactiveSingler<String> singler) {
		SinglerContextBuilder builder = singler.getBuilder();
		
		return singler.as(s -> {
			return builder.context(ctx -> {				
				return s.as(this::inputIntecept)
						.flatMap(id -> repository.findById(collectionName, id))
						.as(this::onFind)
						.as(this::outputIntecept);
			});
		});
	}
	
	private <T> ReactiveSingler<T> inputIntecept(ReactiveSingler<T> singler) {
		ReactiveSingler<T> inteceptedFlow = singler;
		
		for(InputInterceptor interceptor: inputInterceptors) {
			inteceptedFlow = inteceptedFlow.as(interceptor::intecept);
		}
		
		return inteceptedFlow;
	}
	
	private ReactiveStream<Content> outputIntecept(ReactiveStream<Content> stream) {
		ReactiveStream<Content> inteceptedStream = stream;
		
		for(OutputInterceptor interceptor: outputInterceptors) {
			inteceptedStream = inteceptedStream.as(interceptor::intecept);
		}
		
		return inteceptedStream;
	}
	
	private ReactiveSingler<Content> outputIntecept(ReactiveSingler<Content> singler) {
		ReactiveSingler<Content> inteceptedStream = singler;
		
		for(OutputInterceptor interceptor: outputInterceptors) {
			inteceptedStream = inteceptedStream.as(interceptor::intecept);
		}
		
		return inteceptedStream;
	}	
	
	private ReactiveSingler<Content> onFind(ReactiveSingler<Content> singler) {
		ReactiveSingler<Content> result = singler;
		
		for(OnFind on: onFinds) {
			result = result.as(on::on);
		}
		
		return result;
	}
	
	private ReactiveStream<Content> onFind(ReactiveStream<Content> singler) {
		ReactiveStream<Content> result = singler;
		
		for(OnFind on: onFinds) {
			result = result.as(on::on);
		}
		
		return result;
	}
	
}
