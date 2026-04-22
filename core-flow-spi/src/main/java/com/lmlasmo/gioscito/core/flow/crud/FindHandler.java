package com.lmlasmo.gioscito.core.flow.crud;

import java.util.Set;

import com.lmlasmo.gioscito.core.content.Content;
import com.lmlasmo.gioscito.core.flow.crud.content.OutputFieldFilter;
import com.lmlasmo.gioscito.core.flow.crud.inteceptor.InputInteceptor;
import com.lmlasmo.gioscito.core.flow.crud.inteceptor.OutputInteceptor;
import com.lmlasmo.gioscito.core.flow.data.CRUDRepository;
import com.lmlasmo.gioscito.core.flow.data.PsQuery;
import com.lmlasmo.gioscito.core.flow.publisher.ReactiveSingler;
import com.lmlasmo.gioscito.core.flow.publisher.ReactiveStream;
import com.lmlasmo.gioscito.core.flow.publisher.ReactiveSingler.SinglerContextBuilder;

import lombok.Getter;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
public class FindHandler {

	@NonNull @Getter
	private String collectionName;
	
	@NonNull private Set<InputInteceptor> inputInteceptors;
	@NonNull private Set<OutputInteceptor> outputInteceptors;
	@NonNull private OutputFieldFilter outputFieldFilter;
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
			.as(outputFieldFilter::doFilter)
			.as(this::outputIntecept);
		});
	}
	
	public ReactiveSingler<Content> findById(ReactiveSingler<String> singler) {
		SinglerContextBuilder builder = singler.getBuilder();
		
		return singler.as(s -> {
			return builder.context(ctx -> {				
				return s.as(this::inputIntecept)
						.flatMap(id -> repository.findById(collectionName, id))
						.as(outputFieldFilter::doFilter)
						.as(this::outputIntecept);
			});
		});
	}
	
	private <T> ReactiveSingler<T> inputIntecept(ReactiveSingler<T> singler) {
		ReactiveSingler<T> inteceptedFlow = singler;
		
		for(InputInteceptor inteceptor: inputInteceptors) {
			inteceptedFlow = inteceptedFlow.as(inteceptor::intecept);
		}
		
		return inteceptedFlow;
	}
	
	private ReactiveStream<Content> outputIntecept(ReactiveStream<Content> stream) {
		ReactiveStream<Content> inteceptedStream = stream;
		
		for(OutputInteceptor inteceptor: outputInteceptors) {
			inteceptedStream = inteceptedStream.as(inteceptor::intecept);
		}
		
		return inteceptedStream;
	}
	
	private ReactiveSingler<Content> outputIntecept(ReactiveSingler<Content> singler) {
		ReactiveSingler<Content> inteceptedStream = singler;
		
		for(OutputInteceptor inteceptor: outputInteceptors) {
			inteceptedStream = inteceptedStream.as(inteceptor::intecept);
		}
		
		return inteceptedStream;
	}
	
}
