package com.lmlasmo.gioscito.core.flow;

import java.util.List;
import java.util.Set;
import java.util.function.BiConsumer;
import java.util.function.BiFunction;
import java.util.function.BinaryOperator;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.Predicate;
import java.util.function.Supplier;

import com.lmlasmo.gioscito.core.flow.ReactiveSingler.SinglerContextBuilder;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NonNull;

public interface ReactiveStream<T> extends ReactivePublisher<T> {
	
	ReactiveStream<T> operation(Consumer<T> cons);
	
	<R> ReactiveStream<R> map(Function<T, R> mapper);
	
	<R> ReactiveStream<R> flatMap(Function<T, ? extends ReactiveSingler<R>> mapper);
	
	<R> ReactiveStream<R> concatMap(Function<T, ? extends ReactiveSingler<R>> mapper);
	
	ReactiveStream<T> filter(Predicate<T> predicate);
	
	ReactiveStream<T> filterWhen(Function<T, ReactiveSingler<Boolean>> predicate);
	
	ReactiveSingler<T> first();
	
	<R> ReactiveSingler<R> toSingler(Function<List<T>, R> values);
	
	ReactiveSingler<List<T>> toSingler();
	
	<R> ReactiveSingler<R> then(ReactiveSingler<R> singler);
	
	<R> ReactiveStream<R> thenMany(ReactiveStream<R> stream);
	
	ReactiveStream<T> ifEmpty(ReactiveStream<T> stream);
	
	ReactiveSingler<T> reduce(BinaryOperator<T> accumulator);
	
	<U> ReactiveSingler<U> reduce(U identity, BiFunction<U, T, U> accumulator);
	
	<R> ReactiveStream<R> as(Function<ReactiveStream<T>, ? extends ReactiveStream<R>> stream);
	
	ReactiveStream<T> publishOn();
	
	ReactiveStream<T> onErrorResume(Function<Throwable, ReactiveStream<T>> fallback);
	
	ReactiveStream<T> doOnError(Consumer<Throwable> cons);
	
	ReactiveStream<Index<T>> index();
	
	public ReactiveStream<T> contextWriter(Consumer<ReactiveContext> context); 
	
	public ReactiveStream<T> contextWriter(BiConsumer<T, ReactiveContext> context);
	
	StreamContextBuilder getBuilder();
	
	SinglerContextBuilder getSinglerBuilder();
	
	public static interface StreamContextBuilder {
		
		<U> ReactiveStream<U> build(Iterable<U> values);
		
		SinglerContextBuilder singler();

		<T> ReactiveStream<T> empty();
		
		<U> ReactiveStream<U> error(Supplier<? extends Throwable> error);
		
		<R> ReactiveStream<R> context(Function<ReactiveContext, ? extends ReactiveStream<R>> context);
		
		<R> ReactiveStream<R> inputMetadata(Function<InputMetadata, ? extends ReactiveStream<R>> metadata);
		
		<R> ReactiveStream<R> outputMetadata(Function<OutputMetadata, ? extends ReactiveStream<R>> metadata);
		
		default <T> ReactiveStream<T> status(int status) {
			return outputMetadata(mt -> {
				mt.setStatus(status);
				
				return empty();
			});
		}
		
		default <R> ReactiveStream<R> status(int status, ReactiveStream<R> stream) {
			return outputMetadata(mt -> {
				mt.setStatus(status);
				
				return stream;
			});
		}

		default <R> ReactiveSingler<R> status(int status, ReactiveSingler<R> singler) {
			return outputMetadata(mt -> {
				mt.setStatus(status);
				
				return empty();
			})
			.then(singler);
		}
		
		default <T> ReactiveStream<T> error(@NonNull FlowException e) {
			return status(e.getHttpStatus())
					.thenMany(error(() -> e));
		}
		
		default <T> ReactiveStream<T> error(String message) {
			return error(() -> new FlowException(message));
		}
		
		default <T> ReactiveStream<T> error(int httpStatus, String message) {
			return error(() -> new FlowException(httpStatus, message));
		}
		
		default <T> ReactiveStream<T> error(String message, @NonNull ErrorProperty property) {
			return error(() -> new FlowException(message, Set.of(property)));
		}
		
		default <T> ReactiveStream<T> error(int httpStatus, String message, @NonNull ErrorProperty property) {
			return error(() -> new FlowException(httpStatus, message, Set.of(property)));
		}
		
		default <T> ReactiveStream<T> error(String message, @NonNull Set<ErrorProperty> properties) {
			return error(() -> new FlowException(message, properties));
		}
		
		default <T> ReactiveStream<T> error(int httpStatus, String message, @NonNull Set<ErrorProperty> properties) {
			return error(() -> new FlowException(httpStatus, message, properties));
		}
		
	}
	
	@Getter
	@AllArgsConstructor
	public static class Index<T> {
		
		private long index;
		@NonNull private T value;
		
	}
	
}
