package com.lmlasmo.gioscito.core.flow;

import java.util.Optional;
import java.util.Set;
import java.util.function.BiConsumer;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.Predicate;
import java.util.function.Supplier;

import com.lmlasmo.gioscito.core.flow.ReactiveStream.StreamContextBuilder;

import lombok.NonNull;

public interface ReactiveSingler<T> extends ReactivePublisher<T> {
	
	ReactiveSingler<T> operation(Consumer<T> cons);
	
	<R> ReactiveSingler<R> map(Function<T, R> mapper);
	
	<R> ReactiveSingler<R> flatMap(Function<T, ReactiveSingler<R>> mapper);
	
	<R> ReactiveStream<R> flatMapMany(Function<T, ReactiveStream<R>> mapper);
	
	ReactiveSingler<T> filter(Predicate<T> predicate);
	
	<R> ReactiveStream<R> toStream(Function<ReactiveSingler<T>, ReactiveStream<R>> toStream);
	
	<R> ReactiveSingler<R> then(ReactiveSingler<R> singler);
	
	<R> ReactiveStream<R> thenMany(ReactiveStream<R> stream);
	
	ReactiveSingler<T> ifEmpty(ReactiveSingler<T> singler);
	
	<R> ReactiveSingler<R> as(Function<ReactiveSingler<T>, ? extends ReactiveSingler<R>> singler);
	
	ReactiveSingler<T> publishOn();
	
	ReactiveSingler<T> onErrorResume(Function<Throwable, ReactiveSingler<T>> fallback);
	
	ReactiveSingler<T> doOnError(Consumer<Throwable> cons);
	
	public <U> ReactiveSingler<T> contextWriter(Consumer<ReactiveContext> context);
	
	public ReactiveSingler<T> contextWriter(BiConsumer<T, ReactiveContext> context);
	
	Optional<T> get();
	
	SinglerContextBuilder getBuilder();
	
	StreamContextBuilder getStreamBuilder();
	
	public static interface SinglerContextBuilder {
		
		<U> ReactiveSingler<U> build(U value);
		
		StreamContextBuilder stream();

		<T> ReactiveSingler<T> empty();
		
		<T> ReactiveSingler<T> error(Supplier<? extends Throwable> error);
		
		<R> ReactiveSingler<R> context(Function<ReactiveContext, ? extends ReactiveSingler<R>> context);
		
		<R> ReactiveSingler<R> inputMetadata(Function<InputMetadata, ? extends ReactiveSingler<R>> metadata);
		
		<R> ReactiveSingler<R> outputMetadata(Function<OutputMetadata, ? extends ReactiveSingler<R>> metadata);
		
		default <T> ReactiveSingler<T> status(int status) {
			return outputMetadata(mt -> {
				mt.setStatus(status);
				
				return empty();
			});
		}

		default <R> ReactiveSingler<R> status(int status, ReactiveSingler<R> singler) {
			return outputMetadata(mt -> {
				mt.setStatus(status);
				
				return singler;
			});
		}
		
		default <T> ReactiveSingler<T> error(@NonNull FlowException e) {
			return status(e.getHttpStatus())
					.then(error(() -> e));
		}
		
		default <T> ReactiveSingler<T> error(String message) {
			return error(new FlowException(message));
		}
		
		default <T> ReactiveSingler<T> error(int httpStatus, String message) {
			return error(new FlowException(httpStatus, message));
		}
		
		default <T> ReactiveSingler<T> error(String message, @NonNull ErrorProperty property) {
			return error(new FlowException(message, Set.of(property)));
		}
		
		default <T> ReactiveSingler<T> error(int httpStatus, String message, @NonNull ErrorProperty property) {
			return error(new FlowException(httpStatus, message, Set.of(property)));
		}
		
		default <T> ReactiveSingler<T> error(String message, @NonNull Set<ErrorProperty> errors) {
			return error(new FlowException(message, errors));
		}
		
		default <T> ReactiveSingler<T> error(int httpStatus, String message, @NonNull Set<ErrorProperty> properties) {
			return error(new FlowException(httpStatus, message, properties));
		}
		
	}
	
}
