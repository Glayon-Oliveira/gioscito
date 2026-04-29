package com.lmlasmo.gioscito.core.flow.publisher;

import java.util.List;
import java.util.function.BiConsumer;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.Predicate;
import java.util.function.Supplier;

import com.lmlasmo.gioscito.core.flow.publisher.ReactiveSingler.SinglerContextBuilder;

public interface ReactiveStream<T> extends ReactivePublisher<T> {
	
	ReactiveStream<T> operation(Consumer<T> cons);
	
	<R> ReactiveStream<R> map(Function<T, R> mapper);
	
	<R> ReactiveStream<R> flatMap(Function<T, ? extends ReactiveSingler<R>> mapper);
	
	ReactiveStream<T> filter(Predicate<T> predicate);
	
	ReactiveSingler<T> first();
	
	<R> ReactiveSingler<R> toSingler(Function<List<T>, R> values);
	
	ReactiveSingler<List<T>> toSingler();
	
	<R> ReactiveSingler<R> then(ReactiveSingler<R> singler);
	
	<R> ReactiveStream<R> thenMany(ReactiveStream<R> stream);
	
	ReactiveStream<T> ifEmpty(ReactiveStream<T> stream);
	
	<R> ReactiveStream<R> as(Function<ReactiveStream<T>, ? extends ReactiveStream<R>> stream);
	
	ReactiveStream<T> publishOn();
	
	public ReactiveStream<T> contextWriter(Consumer<ReactiveContext> context); 
	
	public ReactiveStream<T> contextWriter(BiConsumer<T, ReactiveContext> context);
	
	StreamContextBuilder getBuilder();
	
	SinglerContextBuilder getSinglerBuilder();
	
	public static interface StreamContextBuilder {
		
		<U> ReactiveStream<U> build(U value);

		ReactiveStream<Void> empty();
		
		<U> ReactiveStream<U> error(Supplier<? extends Throwable> error);
		
		public <R> ReactiveStream<R> context(Function<ReactiveContext, ? extends ReactiveStream<R>> context);
		
	}
	
}
