package com.lmlasmo.gioscito.core.flow.crud;

import java.util.Set;

import com.lmlasmo.gioscito.core.content.Content;
import com.lmlasmo.gioscito.core.flow.crud.content.ContentProcessingStep;
import com.lmlasmo.gioscito.core.flow.crud.content.OutputFieldFilter;
import com.lmlasmo.gioscito.core.flow.crud.content.PreContentProcessing;
import com.lmlasmo.gioscito.core.flow.crud.hook.OnCreate;
import com.lmlasmo.gioscito.core.flow.crud.inteceptor.InputInteceptor;
import com.lmlasmo.gioscito.core.flow.crud.inteceptor.OutputInteceptor;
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
	@NonNull private Set<InputInteceptor> inputInteceptors;
	@NonNull private Set<OutputInteceptor> outputInteceptors;
	@NonNull private Set<OnCreate> onCreates;
	@NonNull private OutputFieldFilter outputFieldFilter;
	@NonNull private CollectionDataValidator dataValidator;
	@NonNull private CRUDRepository repository;
	
	public ReactiveSingler<Content> handle(ReactiveSingler<Content> content) {
		return content.as(c -> inputIntecept(c, true))
				.map(c -> contentProcessing.process(c))
				.as(dataValidator::validate)
				.as(c -> inputIntecept(c, false))
				.flatMap(c -> repository.save(collectionName, c))
				.as(this::onCreate)
				.as(outputFieldFilter::doFilter)
				.as(this::outputIntecept);
	}
	
	private ReactiveSingler<Content> inputIntecept(ReactiveSingler<Content> content, boolean preProcessing) {
		ReactiveSingler<Content> inteceptedContent = content;
		
		for(InputInteceptor inteceptor: inputInteceptors) {
			if(preProcessing &&!inteceptor.getClass().isAnnotationPresent(PreContentProcessing.class)) {
				continue;
			}
			
			inteceptedContent = inteceptedContent.as(inteceptor::intecept);
		}
		
		return inteceptedContent;
	}
	
	private ReactiveSingler<Content> outputIntecept(ReactiveSingler<Content> content) {
		ReactiveSingler<Content> inteceptedContent = content;
		
		for(OutputInteceptor inteceptor: outputInteceptors) {
			inteceptedContent = inteceptedContent.as(inteceptor::intecept);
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
