package com.lmlasmo.gioscito.core.flow.crud;

import java.util.Set;

import com.lmlasmo.gioscito.core.flow.crud.hook.OnDelete;
import com.lmlasmo.gioscito.core.flow.crud.interceptor.InputInterceptor;
import com.lmlasmo.gioscito.core.flow.crud.interceptor.OutputInterceptor;
import com.lmlasmo.gioscito.core.flow.data.CRUDRepository;
import com.lmlasmo.gioscito.core.flow.data.PsQuery;
import com.lmlasmo.gioscito.core.flow.publisher.ReactiveSingler;
import com.lmlasmo.gioscito.core.flow.publisher.ReactiveSingler.SinglerContextBuilder;

import lombok.Getter;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
public class DeleteHandler {
	
	@NonNull @Getter
	private String collectionName;
	
	@NonNull private Set<InputInterceptor> inputInterceptors;
	@NonNull private Set<OutputInterceptor> outputInterceptors;
	@NonNull private Set<OnDelete> onDeletes;
	@NonNull private CRUDRepository repository;
	
	public ReactiveSingler<Long> delete(ReactiveSingler<Void> singler) {
		SinglerContextBuilder builder = singler.getBuilder();
		
		return singler.as(s -> {
			return builder.context(ctx -> {
				PsQuery query = (PsQuery) ctx.get("query");
				
				return s.as(this::inputIntecept)
						.flatMap(c -> repository.delete(collectionName, query))
						.as(this::onDelete)
						.as(this::outputIntecept);
			});
		});
	}
	
	public ReactiveSingler<Long> deleteById(ReactiveSingler<String> singler) {
		SinglerContextBuilder builder = singler.getBuilder();
		
		return singler.as(s -> {
			return builder.context(ctx -> {				
				return s.as(this::inputIntecept)
						.flatMap(id -> repository.deleteById(collectionName, id))
						.as(this::outputIntecept);
			});
		});
	}
	
	private <T> ReactiveSingler<T> inputIntecept(ReactiveSingler<T> singler) {
		ReactiveSingler<T> inteceptedContent = singler;
		
		for(InputInterceptor interceptor: inputInterceptors) {
			inteceptedContent = inteceptedContent.as(interceptor::intecept);
		}
		
		return inteceptedContent;
	}
	
	private ReactiveSingler<Long> outputIntecept(ReactiveSingler<Long> singler) {
		ReactiveSingler<Long> inteceptedContent = singler;
		
		for(OutputInterceptor interceptor: outputInterceptors) {
			inteceptedContent = inteceptedContent.as(interceptor::intecept);
		}
		
		return inteceptedContent;
	}
	
	private ReactiveSingler<Long> onDelete(ReactiveSingler<Long> singler) {
		ReactiveSingler<Long> result = singler;
		
		for(OnDelete on: onDeletes) {
			result = result.as(on::on);
		}
		
		return result;
	}
	
}
