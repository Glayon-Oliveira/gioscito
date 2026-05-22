package com.lmlasmo.gioscito.core.flow.crud;

import java.util.Set;

import com.lmlasmo.gioscito.core.content.Content;
import com.lmlasmo.gioscito.core.flow.crud.content.ContentProcessingStep;
import com.lmlasmo.gioscito.core.flow.crud.content.PreContentProcessing;
import com.lmlasmo.gioscito.core.flow.crud.hook.OnUpdate;
import com.lmlasmo.gioscito.core.flow.crud.interceptor.InputInterceptor;
import com.lmlasmo.gioscito.core.flow.crud.interceptor.OutputInterceptor;
import com.lmlasmo.gioscito.core.flow.data.CRUDRepository;
import com.lmlasmo.gioscito.core.flow.data.PsQuery;
import com.lmlasmo.gioscito.core.flow.data.PsUpdate;
import com.lmlasmo.gioscito.core.flow.data.validation.CollectionDataValidator;
import com.lmlasmo.gioscito.core.flow.publisher.ReactiveSingler;
import com.lmlasmo.gioscito.core.flow.publisher.ReactiveSingler.SinglerContextBuilder;

import lombok.Getter;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
public class UpdateHandler {
	
	@NonNull @Getter
	private String collectionName;
		
	@NonNull private ContentProcessingStep contentProcessing;
	@NonNull private Set<InputInterceptor> inputInterceptors;
	@NonNull private Set<OutputInterceptor> outputInterceptors;
	@NonNull private Set<OnUpdate> onUpdates;
	@NonNull private CollectionDataValidator dataValidator;
	@NonNull private CRUDRepository repository;	
	
	public ReactiveSingler<Long> update(ReactiveSingler<Content> content) {
		SinglerContextBuilder builder = content.getBuilder();
		
		return content.flatMap(c -> {
			return builder.context(ctx -> {
				PsQuery query = (PsQuery) ctx.get("query");
				
				return inputIntecept(builder.build(c), true)
						.map(c2 -> contentProcessing.process(c2))
						.as(dataValidator::validate)
						.as(as -> inputIntecept(as, false))
						.map(this::toPsUpdate)
						.flatMap(u -> repository.update(collectionName, query, u))
						.as(this::onUpdate)
						.as(this::outputIntecept);
			});
		});
	}
	
	public ReactiveSingler<Content> updateById(ReactiveSingler<Content> content) {
		SinglerContextBuilder builder = content.getBuilder();
		
		return content.flatMap(c -> {
			return builder.context(ctx -> {
				String id = ctx.get("id").toString();
				
				return inputIntecept(builder.build(c), true)
						.map(c2 -> contentProcessing.process(c2))
						.as(dataValidator::validate)
						.as(as -> inputIntecept(as, false))
						.map(this::toPsUpdate)
						.flatMap(u -> repository.updateById(collectionName, id, u))
						.as(this::onUpdate)
						.as(this::outputIntecept);
			});
		});
	}
	
	private PsUpdate toPsUpdate(Content content) {
		return new PsUpdate().setAll(content.toMap());
	}
	
	private ReactiveSingler<Content> inputIntecept(ReactiveSingler<Content> content, boolean preProcessing) {
		ReactiveSingler<Content> inteceptedContent = content;
		
		for(InputInterceptor interceptor: inputInterceptors) {
			if(preProcessing != interceptor.getClass().isAnnotationPresent(PreContentProcessing.class)) {
				continue;
			}
			
			inteceptedContent = inteceptedContent.as(interceptor::intecept);
		}
		
		return inteceptedContent;
	}
	
	private <R> ReactiveSingler<R> outputIntecept(ReactiveSingler<R> content) {
		ReactiveSingler<R> inteceptedContent = content;
		
		for(OutputInterceptor interceptor: outputInterceptors) {
			inteceptedContent = inteceptedContent.as(interceptor::intecept);
		}
		
		return inteceptedContent;
	}
	
	private <R> ReactiveSingler<R> onUpdate(ReactiveSingler<R> singler) {
		ReactiveSingler<R> result = singler;
		
		for(OnUpdate on: onUpdates) {
			result = result.as(on::on);
		}
		
		return result;
	}
	
}
