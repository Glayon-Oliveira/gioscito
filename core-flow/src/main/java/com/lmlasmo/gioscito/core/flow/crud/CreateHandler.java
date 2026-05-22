package com.lmlasmo.gioscito.core.flow.crud;

import java.util.Set;

import com.lmlasmo.gioscito.core.content.Content;
import com.lmlasmo.gioscito.core.flow.crud.content.ContentProcessingStep;
import com.lmlasmo.gioscito.core.flow.crud.content.PreContentProcessing;
import com.lmlasmo.gioscito.core.flow.crud.hook.OnCreate;
import com.lmlasmo.gioscito.core.flow.crud.interceptor.InputInterceptor;
import com.lmlasmo.gioscito.core.flow.crud.interceptor.OutputInterceptor;
import com.lmlasmo.gioscito.core.flow.data.CRUDRepository;
import com.lmlasmo.gioscito.core.flow.data.validation.CollectionDataValidator;
import com.lmlasmo.gioscito.core.flow.publisher.ReactiveSingler;

import lombok.Getter;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
public class CreateHandler {
	
	@NonNull @Getter 
	private String collectionName;
	
	@NonNull private ContentProcessingStep contentProcessing;
	@NonNull private Set<InputInterceptor> inputInterceptors;
	@NonNull private Set<OutputInterceptor> outputInterceptors;
	@NonNull private Set<OnCreate> onCreates;
	@NonNull private CollectionDataValidator dataValidator;
	@NonNull private CRUDRepository repository;
	
	public ReactiveSingler<Content> handle(ReactiveSingler<Content> content) {
		return content.as(c -> inputIntecept(c, true))
				.map(c -> contentProcessing.process(c))
				.as(dataValidator::validate)
				.as(c -> inputIntecept(c, false))
				.flatMap(c -> repository.save(collectionName, c))
				.as(this::onCreate)
				.as(this::outputIntecept);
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
	
	private ReactiveSingler<Content> outputIntecept(ReactiveSingler<Content> content) {
		ReactiveSingler<Content> inteceptedContent = content;
		
		for(OutputInterceptor interceptor: outputInterceptors) {
			inteceptedContent = inteceptedContent.as(interceptor::intecept);
		}
		
		return inteceptedContent;
	}
	
	private ReactiveSingler<Content> onCreate(ReactiveSingler<Content> content) {
		ReactiveSingler<Content> result = content;
		
		for(OnCreate on: onCreates) {
			result = result.as(on::on);
		}
		
		return result;
	}
	
}
