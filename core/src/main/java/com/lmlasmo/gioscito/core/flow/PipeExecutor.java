package com.lmlasmo.gioscito.core.flow;

import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.Set;
import java.util.stream.Collectors;

import com.lmlasmo.gioscito.core.flow.ReactiveSingler.SinglerContextBuilder;
import com.lmlasmo.gioscito.core.flow.content.Content;
import com.lmlasmo.gioscito.core.flow.content.ContentDefinition;
import com.lmlasmo.gioscito.core.flow.content.ContentParserException;
import com.lmlasmo.gioscito.core.flow.content.ContentProcessor;
import com.lmlasmo.gioscito.core.flow.content.update.UpdateContent;
import com.lmlasmo.gioscito.core.flow.data.PsQueryProducer;
import com.lmlasmo.gioscito.core.flow.filter.FilterChain;
import com.lmlasmo.gioscito.core.schema.PipeInput;
import com.lmlasmo.gioscito.core.schema.PipeInput.Param;
import com.lmlasmo.gioscito.core.schema.PipeSchema;
import com.lmlasmo.gioscito.core.schema.PipeStepOutput.OutputType;
import com.lmlasmo.gioscito.core.util.ContentHelper;
import com.lmlasmo.gioscito.core.util.PreContentProcessing;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
@AllArgsConstructor
public class PipeExecutor {

	@Getter
	@NonNull
	private String name;
	
	@Getter
	@NonNull
	private PipeSchema pipe;
	
	@NonNull private PipeStepChain pipeStepChain;
	private ContentProcessor contentProcessor;
	private FilterChain filterChain;
	private Set<InputInterceptor> inputInterceptors;
	
	private PsQueryProducer queryProducer;
	
	public ReactivePublisher<? extends ContentDefinition> exec(ReactiveSingler<? extends ContentDefinition> input) {
		SinglerContextBuilder builder = input.getBuilder();
		
		ReactiveSingler<ContentDefinition> result = (ReactiveSingler<ContentDefinition>) input
				.contextWriter(wctx -> wctx.put("pipeName", name))
				.flatMap(a -> verifyHeadersAndParams(builder).then(builder.build(a)))
				.ifEmpty(verifyHeadersAndParams(builder).then(builder.empty()))
				.as(this::doFilter)
				.flatMap(a -> produceQuery(builder).then(builder.build(a)))
				.ifEmpty(produceQuery(builder).then(builder.empty()))
				.flatMap(a -> extractVariables(builder).then(builder.build(a)))
				.ifEmpty(extractVariables(builder).then(builder.empty()))				
				.map(this::removeIgnoredFields)
				.flatMap(c -> inputIntecept(builder.build(c), true))
				.ifEmpty(inputIntecept(builder.empty(), true))
				.map(this::processContent)
				.flatMap(c -> inputIntecept(builder.build(c), false))
				.ifEmpty(inputIntecept(builder.empty(), false));
		
		if(pipeStepChain.finalOutputType() == OutputType.STREAM) {
			return result.flatMapMany(c -> castToStream(pipeStepChain.doPipe(builder.build(c))))
					.ifEmpty(castToStream(pipeStepChain.doPipe(builder.empty())));
		}
		
		return result.flatMap(c -> castToSingler(pipeStepChain.doPipe(builder.build(c))))
				.ifEmpty(castToSingler(pipeStepChain.doPipe(builder.empty())));
	}
	
	private ContentDefinition processContent(ContentDefinition definition) {
		PipeInput input = pipe.getInput();
		
		if(!input.isDefined() || input.getBody() == null) {
			throw new IllegalStateException();
		}
		
		return definition instanceof Content content
				? contentProcessor.process(content)
				: contentProcessor.process((UpdateContent) definition);
	}
	
	private <T extends ContentDefinition> ReactiveSingler<T> doFilter(ReactiveSingler<T> singler) {
		return filterChain != null
				? filterChain.doFilter(singler)
				: singler;
	}
	
	private <T extends ContentDefinition> ReactiveSingler<T> inputIntecept(ReactiveSingler<T> input, boolean preProcessing) {
		ReactiveSingler<T> inteceptedContent = input;
		
		for(InputInterceptor interceptor: inputInterceptors) {
			if(preProcessing != interceptor.getClass().isAnnotationPresent(PreContentProcessing.class)) {
				continue;
			}
			
			inteceptedContent = inteceptedContent.as(interceptor::intecept);
		}
		
		return inteceptedContent;
	}
	
	private ReactiveSingler<? extends ContentDefinition> verifyHeadersAndParams(SinglerContextBuilder builder) {
		if(!pipe.getInput().isDefined()) {
			return builder.empty();
		}
		
		Set<String> headers = pipe.getInput().getHeaders();
		Set<Param> params = pipe.getInput().getParams();
		
		if(headers.isEmpty()) {
			return builder.empty();
		}
		
		return builder.inputMetadata(im -> {
			Set<String> missingHeaders = headers.stream()
					.filter(h -> !im.getHeaders().containsKey(h))
					.collect(Collectors.toSet());
			
			if(!missingHeaders.isEmpty()) {
				return builder.error(() -> new MissingHeadersException("The required headers are missing", missingHeaders));
			}
			
			Set<String> missingParams = params.stream()
					.filter(p -> p.isRequired())
					.map(Param::getName)
					.filter(p -> !im.getParams().containsKey(p))
					.collect(Collectors.toSet());
			
			if(!missingParams.isEmpty()) {
				return builder.error(() -> new MissingParametersException("The required parameters are missing.", missingParams));
			}
			
			Map<String, Object> paramsMap = im.getParams()
					.entrySet()
					.stream()
					.collect(Collectors.toMap(Entry::getKey, ey -> (Object) ey.getValue()));
			
			Content content = new Content(paramsMap);
			
			try {
				contentProcessor.parse(content);
			}catch(ContentParserException ex) {
				return builder.error(() -> new ParameterParserException("Parse of the parameters: Failed", ex.getFieldsErrors()));
			}
			
			return builder.empty();
		});
	} 
	
	private ReactiveSingler<? extends ContentDefinition> produceQuery(SinglerContextBuilder builder) {
		if(pipe.getInput().getQuery() == null) {
			return builder.empty();
		}
		
		return builder.inputMetadata(im -> builder.build(queryProducer.produce(im.getParams())))
				.contextWriter((pq, wctx) -> wctx.putIfAbsent("query", pq))
				.then(builder.empty());
	}
	
	private ReactiveSingler<? extends ContentDefinition> extractVariables(SinglerContextBuilder builder) {
		return builder.inputMetadata(in -> builder.build(in))
				.contextWriter((in, wctx) -> {
					for(Entry<String, Object> ey: in.getPathVariables(pipe.getCommand()).entrySet()) {
						Content tempContent = new Content(Map.of(ey.getKey(), ey.getValue()));
				
						Object value = contentProcessor.parse(tempContent)
								.getValue(ey.getKey());
						
						wctx.put(ey.getKey(), value);
					}
				})
				.then(builder.empty());
	}
	
	private ContentDefinition removeIgnoredFields(ContentDefinition definition) {
		if(definition instanceof Content content) {
			for(String field: pipe.getInput().getBody().getIgnoredFields()) {
				content = ContentHelper.onField(
						content,
						List.of(field.split("\\.")),
						new ContentHelper.UnsetterOperator(
							(full, parent, path, value) ->  path.replaceAll("\\[.*?\\]", "").equals(field)));
			}
			
			definition = content;
		}else {
			UpdateContent update = (UpdateContent) definition;
			
			pipe.getInput().getBody().getIgnoredFields()
			.forEach(f -> {
				update.getSetter().remove(f);
				update.getUnsetter().remove(f);
			});
		}
		
		return definition;
	}
	
	@SuppressWarnings("unchecked")
	private ReactiveSingler<ContentDefinition> castToSingler(ReactivePublisher<? extends ContentDefinition> publisher) {
		return (ReactiveSingler<ContentDefinition>) publisher;
	}
	
	@SuppressWarnings("unchecked")
	private ReactiveStream<ContentDefinition> castToStream(ReactivePublisher<? extends ContentDefinition> publisher) {
		return (ReactiveStream<ContentDefinition>) publisher;
	}
	
}
