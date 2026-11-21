package com.lmlasmo.gioscito.core.flow;

import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.atomic.AtomicBoolean;

import com.lmlasmo.gioscito.core.flow.ReactiveSingler.SinglerContextBuilder;
import com.lmlasmo.gioscito.core.flow.ReactiveStream.StreamContextBuilder;
import com.lmlasmo.gioscito.core.flow.content.ContentDefinition;
import com.lmlasmo.gioscito.core.schema.PipeStepInput.InputType;
import com.lmlasmo.gioscito.core.schema.PipeStepOutput.OutputType;

import lombok.NonNull;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
public class PipeStepChain {

	@NonNull private List<PipeStepExecutor> steps;
	@NonNull private Map<String, ContentBinding> bindings;
	@NonNull private Map<String, Set<InputInterceptor>> inputInterceptors;
	@NonNull private Map<String, Set<OutputInterceptor>> outputInterceptors;
	
	public OutputType finalOutputType() {
		OutputType type = OutputType.UNI;
		
		for(int cc = steps.size()-1; cc >= 0; cc--) {
			PipeStepExecutor executor = steps.get(cc);
			
			if(executor.getOutput().getType() == OutputType.SAME) {
				continue;
			}else {
				type = executor.getOutput().getType();
				break;
			}
		}
		
		return type;
	}
	
	@SuppressWarnings("unchecked")
	public ReactivePublisher<? extends ContentDefinition> doPipe(ReactiveSingler<? extends ContentDefinition>  in) {
		SinglerContextBuilder builder = in.getBuilder();
		ReactivePublisher<? extends ContentDefinition> result = in;		
		
		if(steps.isEmpty()) {
			return in.then(status(200, null, builder));
		}
		
		AtomicBoolean replaced = new AtomicBoolean(false);
		
		for(int cc = 0; cc < steps.size(); cc++) {
			PipeStepExecutor executor = steps.get(cc);
			
			String name = executor.getName();
			
			if(executor.getOutput().getOutputBody() != null && !replaced.get()) {
				replaced.set(true);
			}
			
			if(result instanceof ReactiveSingler<?>) {
				ReactiveSingler<ContentDefinition> singler = (ReactiveSingler<ContentDefinition>) result;
				
				if(executor.getInput().getType() == InputType.STREAM) {
					result = singler.thenMany(singler.getStreamBuilder().error(() -> new InputTypeException(
							"The step '%s' expect just a value, but was provided a stream."
							)));
				}else {
					if(cc > 0) {
						singler = singler
								.flatMap(c -> status(200, c, builder))
								.ifEmpty(status(200, null, builder));
					}
					
					result = singler.map(c -> bindContent((ContentDefinition) c, name))
							.as(s -> inputIntecept(name, s));
				}
				
				result = outputInteceptor(name, executor.exec(result));
			}else {
				ReactiveStream<ContentDefinition> stream = ((ReactiveStream<ContentDefinition>) result);
				StreamContextBuilder streamBuilder = stream.getBuilder();
				
				if(executor.getInput().getType() == InputType.UNI) {
					result = stream.then(builder.error(() -> new InputTypeException(
							"The step '%s' expect just a value, but was provided a stream."
							)));
				}else {
					result = stream
							.map(c -> bindContent(c, name))
							.flatMap(c -> builder.build(c).as(s -> inputIntecept(name, s)))
							.ifEmpty(inputIntecept(name, builder.empty()).thenMany(streamBuilder.empty()));
				}
				
				result = outputInteceptor(name, executor.exec(result));
			}
		}
		
		if(result instanceof ReactiveSingler<?> singler && !replaced.get()) {
			result = singler.then(singler.getBuilder().empty());
		}
		
		return status(200, result);
	}
	
	private <T extends ContentDefinition> ReactivePublisher<T> status(int status, ReactivePublisher<T> publisher) {
		if(publisher instanceof ReactiveSingler) {
			ReactiveSingler<T> singler = (ReactiveSingler<T>) publisher;
			
			return singler
					.flatMap(c -> status(status, c, singler.getBuilder()))
					.ifEmpty(status(status, null, singler.getBuilder()));
		}else {
			ReactiveStream<T> stream = (ReactiveStream<T>) publisher;
			
			return stream
					.flatMap(c -> status(status, c, stream.getSinglerBuilder()))
					.ifEmpty(status(status, stream.getBuilder()));
		}
	}
	
	private <T extends ContentDefinition> ReactiveSingler<T> status(int status, T value, SinglerContextBuilder builder) {
		return builder.outputMetadata(mt -> {
			if(mt.getStatus() != null) {
				return (value == null)
						? builder.empty()
						: builder.build(value);
			}
			
			return (value == null)
					? builder.status(status)
					: builder.status(status, builder.build(value)); 
		});
	}
	
	private <T extends ContentDefinition> ReactiveStream<T> status(int status, StreamContextBuilder builder) {
		return builder.outputMetadata(mt -> {
			if(mt.getStatus() != null) {
				return builder.empty();
			}
			
			return builder.status(status);
		});
	}
	
	@SuppressWarnings("unchecked")
	private <T extends ContentDefinition> T bindContent(T content, String name) {
		return (T) bindings.get(name).bind(content);
	}
	
	private <T extends ContentDefinition> ReactiveSingler<T> inputIntecept(String name, ReactiveSingler<T> input) {
		ReactiveSingler<T> result = input;
		
		for(InputInterceptor interceptor: inputInterceptors.get(name)) {
			result = result.as(interceptor::intecept);
		}
		
		return result;
	}
	
	private <T extends ContentDefinition> ReactivePublisher<T> outputInteceptor(String name, ReactivePublisher<T> publisher) {
		ReactivePublisher<T> result = publisher;
		
		for(OutputInterceptor interceptor: outputInterceptors.get(name)) {
			if(result instanceof ReactiveSingler<?>) {
				result = ((ReactiveSingler<T>) result).as(interceptor::intecept);
			}else {
				result = ((ReactiveStream<T>) result).as(interceptor::intecept);
			}
		}
		
		return result;
	}
	
	
}
