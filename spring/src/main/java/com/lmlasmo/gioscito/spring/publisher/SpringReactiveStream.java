package com.lmlasmo.gioscito.spring.publisher;

import java.util.List;
import java.util.function.BiConsumer;
import java.util.function.BiFunction;
import java.util.function.BinaryOperator;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.Predicate;
import java.util.function.Supplier;

import com.lmlasmo.gioscito.core.flow.InputMetadata;
import com.lmlasmo.gioscito.core.flow.OutputMetadata;
import com.lmlasmo.gioscito.core.flow.publisher.ReactiveContext;
import com.lmlasmo.gioscito.core.flow.publisher.ReactiveContext.UnmodifiableReactiveContext;
import com.lmlasmo.gioscito.core.flow.publisher.ReactiveSingler;
import com.lmlasmo.gioscito.core.flow.publisher.ReactiveSingler.SinglerContextBuilder;
import com.lmlasmo.gioscito.core.flow.publisher.ReactiveStream;
import com.lmlasmo.gioscito.spring.publisher.SpringReactiveSingler.SpringSinglerContextBuilder;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import reactor.core.scheduler.Schedulers;
import reactor.util.context.Context;

@RequiredArgsConstructor
public class SpringReactiveStream<T> implements ReactiveStream<T> {
	
	public static final String REACTIVE_CONTEXT = SpringReactiveSingler.REACTIVE_CONTEXT;
	public static final String INPUT_METADATA = SpringReactiveSingler.INPUT_METADATA;
	public static final String OUTPUT_METADATA = SpringReactiveSingler.OUTPUT_METADATA;
	
	@Getter
	private Flux<T> flux;
	
	public SpringReactiveStream(Flux<T> flux) {
		this.flux = flux.contextWrite(ctx -> {
			Context fctx = ctx;
			
			if(!fctx.hasKey(REACTIVE_CONTEXT)) {
				fctx = fctx.put(REACTIVE_CONTEXT, new ReactiveContext());
			}
			
			return fctx;
		});
	}
	
	@SafeVarargs
	public static <T> SpringReactiveStream<T> just(T... values) {
		return new SpringReactiveStream<>(Flux.just(values));
	}
	
	public static SpringReactiveStream<Void> empty() {
		return new SpringReactiveStream<>(Flux.empty());
	}
	
	public static <T> SpringReactiveStream<T> error(Supplier<? extends Throwable> error) {
		return new SpringReactiveStream<T>(Flux.error(error));
	}

	@Override
	public ReactiveStream<T> operation(Consumer<T> cons) {
		return new SpringReactiveStream<>(flux.doOnNext(cons));
	}

	@Override
	public <R> ReactiveStream<R> map(Function<T, R> mapper) {
		return new SpringReactiveStream<>(flux.map(mapper));
	}

	@SuppressWarnings("unchecked")
	@Override
	public <R> ReactiveStream<R> flatMap(Function<T, ? extends ReactiveSingler<R>> mapper) {
		Flux<R> result = flux.flatMap(t -> {
			SpringReactiveSingler<R> stream = (SpringReactiveSingler<R>) mapper.apply(t);

			return stream.getMono();
		});

		return new SpringReactiveStream<>(result);
	}
	
	@SuppressWarnings("unchecked")
	@Override
	public <R> ReactiveStream<R> concatMap(Function<T, ? extends ReactiveSingler<R>> mapper) {
		return flux.concatMap(v -> {
			SpringReactiveSingler<R> singler = (SpringReactiveSingler<R>) mapper.apply(v);
			
			return singler.getMono();
		})
		.as(SpringReactiveStream::new);
	}

	@Override
	public ReactiveStream<T> filter(Predicate<T> predicate) {
		return new SpringReactiveStream<>(flux.filter(predicate));
	}
	
	@Override
	public ReactiveStream<T> filterWhen(Function<T, ReactiveSingler<Boolean>> predicate) {
		return flux.filterWhen(v -> {
			SpringReactiveSingler<Boolean> singler = (SpringReactiveSingler<Boolean>) predicate.apply(v);
			
			return singler.getMono();
		})
		.as(SpringReactiveStream::new);
	}

	@Override
	public ReactiveSingler<T> first() {
		return new SpringReactiveSingler<>(flux.next());
	}

	@Override
	public <R> ReactiveSingler<R> toSingler(Function<List<T>, R> values) {
		Mono<R> mono = flux.collectList().map(values);
		return new SpringReactiveSingler<>(mono);
	}
	
	@Override
	public ReactiveSingler<List<T>> toSingler() {		
		return new SpringReactiveSingler<>(this.flux.collectList());
	}
	
	@Override
	public <R> ReactiveSingler<R> then(ReactiveSingler<R> singler) {
		SpringReactiveSingler<R> springSingler = (SpringReactiveSingler<R>) singler;

		return new SpringReactiveSingler<>(flux.then(springSingler.getMono()));
	}

	@Override
	public <R> ReactiveStream<R> thenMany(ReactiveStream<R> stream) {
		SpringReactiveStream<R> springStream = (SpringReactiveStream<R>) stream;

		return new SpringReactiveStream<>(flux.thenMany(springStream.getFlux()));
	}
	
	@Override
	public ReactiveStream<T> ifEmpty(ReactiveStream<T> stream) {
		SpringReactiveStream<T> springStream = (SpringReactiveStream<T>) stream;
		
		return this.flux.switchIfEmpty(springStream.getFlux())
				.as(SpringReactiveStream::new);
	}
	
	@Override
	public ReactiveSingler<T> reduce(BinaryOperator<T> accumulator) {
		return flux.reduce((t, u) -> {
			return accumulator.apply(t, u);
		})
		.as(SpringReactiveSingler::new);
	}

	@Override
	public <U> ReactiveSingler<U> reduce(U identity, BiFunction<U, T, U> accumulator) {
		return flux.reduce(identity, (t, u) -> {
			return accumulator.apply(t, u);
		})
		.as(SpringReactiveSingler::new);
	}

	@Override
	public <R> ReactiveStream<R> as(Function<ReactiveStream<T>, ? extends ReactiveStream<R>> stream) {
		return stream.apply(this);
	}

	@Override
	public ReactiveStream<T> publishOn() {
		return new SpringReactiveStream<>(
			flux.publishOn(Schedulers.boundedElastic())
		);
	}
	
	@Override
	public ReactiveStream<T> onErrorResume(Function<Throwable, ReactiveStream<T>> fallback) {
		return flux.onErrorResume(t -> {
			SpringReactiveStream<T> stream = (SpringReactiveStream<T>) fallback.apply(t);
			
			return stream.flux;
		})
		.as(SpringReactiveStream::new);
	}

	@Override
	public ReactiveStream<T> doOnError(Consumer<Throwable> cons) {
		return flux.doOnError(cons).as(SpringReactiveStream::new);
	}

	@Override
	public ReactiveStream<Index<T>> index() {
		return flux.index()
				.map(tp -> new Index<T>(tp.getT1(), tp.getT2()))
				.as(a -> new SpringReactiveStream<Index<T>>(a));
	}

	@Override
	public StreamContextBuilder getBuilder() {
		return new SpringStreamContextBuilder();
	}
	
	@Override
	public SinglerContextBuilder getSinglerBuilder() {
		return new SpringSinglerContextBuilder();
	}

	@Override
	public ReactiveStream<T> contextWriter(Consumer<ReactiveContext> context) {
		Flux<T> result = this.flux.contextWrite(ctx -> {
			ReactiveContext reactCtx = ctx.get(REACTIVE_CONTEXT);
	        context.accept(reactCtx);
	        
	        return ctx;
		});

		return new SpringReactiveStream<>(result);
	}

	@Override
	public ReactiveStream<T> contextWriter(BiConsumer<T, ReactiveContext> context) {
		Flux<T> result = this.flux.flatMap(v -> {
			return Mono.just(v)
					.contextWrite(wctx -> {
						ReactiveContext reactCtx = wctx.get(REACTIVE_CONTEXT);
						context.accept(v, reactCtx);
						return wctx.put(REACTIVE_CONTEXT, reactCtx);
					});
		});

		return new SpringReactiveStream<>(result);
	}
	
	public static class SpringStreamContextBuilder implements StreamContextBuilder {

		@Override
		public <U> ReactiveStream<U> build(Iterable<U> values) {
			return Flux.fromIterable(values).as(SpringReactiveStream::new);
		}

		@Override
		public SinglerContextBuilder singler() {
			return new SpringSinglerContextBuilder();
		}

		@Override
		public ReactiveStream<Void> empty() {
			return SpringReactiveStream.empty();
		}
		
		@Override
		public <U> ReactiveStream<U> error(Supplier<? extends Throwable> error) {
			return SpringReactiveStream.error(error);
		}
		
		@SuppressWarnings("unchecked")
		@Override
		public <R> ReactiveStream<R> context(Function<ReactiveContext, ? extends ReactiveStream<R>> context) {
			return Flux.deferContextual(ctx -> {
					ReactiveContext reactCtx = ctx.get(REACTIVE_CONTEXT);
					
					SpringReactiveStream<R> stream = (SpringReactiveStream<R>) context.apply(
							new UnmodifiableReactiveContext(reactCtx)
							);

				return stream.getFlux();
			})
			.as(SpringReactiveStream::new);
		}
		
		@SuppressWarnings("unchecked")
		@Override
		public <R> ReactiveStream<R> inputMetadata(Function<InputMetadata, ? extends ReactiveStream<R>> metadata) {
			return Flux.deferContextual(ctx -> {
				InputMetadata meta = ctx.get(INPUT_METADATA);
				
				SpringReactiveStream<R> stream = (SpringReactiveStream<R>) metadata.apply(
						meta
						);

				return stream.getFlux();
			})
			.as(SpringReactiveStream::new);
		}
		
		@SuppressWarnings("unchecked")
		@Override
		public <R> ReactiveStream<R> outputMetadata(Function<OutputMetadata, ? extends ReactiveStream<R>> metadata) {
			return Flux.deferContextual(ctx -> {
				OutputMetadata meta = ctx.get(OUTPUT_METADATA);
				
				SpringReactiveStream<R> stream = (SpringReactiveStream<R>) metadata.apply(
						meta
						);

				return stream.getFlux();
			})
			.as(SpringReactiveStream::new);
		}

	}

}
