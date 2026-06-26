package com.lmlasmo.gioscito.core.flow.crud;

import java.util.Set;

import com.lmlasmo.gioscito.core.content.Content;
import com.lmlasmo.gioscito.core.flow.crud.content.ContentProcessingStep;
import com.lmlasmo.gioscito.core.flow.crud.content.PreContentProcessing;
import com.lmlasmo.gioscito.core.flow.crud.hook.OnUpdate;
import com.lmlasmo.gioscito.core.flow.crud.interceptor.InputInterceptor;
import com.lmlasmo.gioscito.core.flow.crud.interceptor.OutputInterceptor;
import com.lmlasmo.gioscito.core.flow.crud.update.UpdateContent;
import com.lmlasmo.gioscito.core.flow.data.CRUDRepository;
import com.lmlasmo.gioscito.core.flow.data.PsQuery;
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
	
	public <T> ReactiveSingler<Long> update(ReactiveSingler<UpdateContent> content) {
		SinglerContextBuilder builder = content.getBuilder();
		
		return content.flatMap(uc -> {
			return builder.context(ctx -> {
				PsQuery query = (PsQuery) ctx.get("query");
				
				return inputIntecept(builder.build(uc), true)
						.flatMap(uc2 -> {
							return builder.build(contentProcessing.process(uc2.toContent()))
									.as(dataValidator::validate)
									.map(uc2::rebuild);
						})
						.as(as -> inputIntecept(as, false))
						.flatMap(u -> repository.update(collectionName, query, u))
						.as(this::onUpdate)
						.as(this::outputIntecept);
			});
		});
	}
	
	public <T> ReactiveSingler<Content> updateById(ReactiveSingler<UpdateContent> content) {
		SinglerContextBuilder builder = content.getBuilder();
		
		return content.flatMap(uc -> {
			return builder.context(ctx -> {
				String id = ctx.get("id").toString();
				
				return inputIntecept(builder.build(uc), true)
						.flatMap(uc2 -> {
							return builder.build(contentProcessing.process(uc2.toContent()))
									.as(dataValidator::validate)
									.map(uc2::rebuild);
						})						
						.as(as -> inputIntecept(as, false))
						.flatMap(u -> repository.updateById(collectionName, id, u))
						.as(this::onUpdate)
						.as(this::outputIntecept);
			});
		});
	}
	
	private <T> ReactiveSingler<UpdateContent> inputIntecept(ReactiveSingler<UpdateContent> content, boolean preProcessing) {
		ReactiveSingler<UpdateContent> inteceptedContent = content;
		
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
