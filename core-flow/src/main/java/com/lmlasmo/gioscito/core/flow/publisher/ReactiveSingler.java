package com.lmlasmo.gioscito.core.flow.publisher;

import java.util.Optional;
import java.util.function.BiConsumer;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.Predicate;
import java.util.function.Supplier;

import com.lmlasmo.gioscito.core.flow.InputMetadata;
import com.lmlasmo.gioscito.core.flow.OutputMetadata;
import com.lmlasmo.gioscito.core.flow.publisher.ReactiveStream.StreamContextBuilder;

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

		ReactiveSingler<Void> empty();
		
		<T> ReactiveSingler<T> error(Supplier<? extends Throwable> error);
		
		public <R> ReactiveSingler<R> context(Function<ReactiveContext, ? extends ReactiveSingler<R>> context);
		
		public <R> ReactiveSingler<R> inputMetadata(Function<InputMetadata, ? extends ReactiveSingler<R>> metadata);
		
		public <R> ReactiveSingler<R> outputMetadata(Function<OutputMetadata, ? extends ReactiveSingler<R>> metadata);
		
	}
	
}
