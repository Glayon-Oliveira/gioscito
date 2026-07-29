package com.lmlasmo.gioscito.spring.publisher;

import java.util.Optional;
import java.util.function.BiConsumer;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.Predicate;
import java.util.function.Supplier;

import com.lmlasmo.gioscito.core.flow.InputMetadata;
import com.lmlasmo.gioscito.core.flow.OutputMetadata;
import com.lmlasmo.gioscito.core.flow.publisher.ReactiveContext;
import com.lmlasmo.gioscito.core.flow.publisher.ReactiveContext.UnmodifiableReactiveContext;
import com.lmlasmo.gioscito.core.flow.publisher.ReactiveSingler;
import com.lmlasmo.gioscito.core.flow.publisher.ReactiveStream;
import com.lmlasmo.gioscito.core.flow.publisher.ReactiveStream.StreamContextBuilder;
import com.lmlasmo.gioscito.spring.publisher.SpringReactiveStream.SpringStreamContextBuilder;

import lombok.Getter;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import reactor.core.scheduler.Schedulers;
import reactor.util.context.Context;

@RequiredArgsConstructor
public class SpringReactiveSingler<T> implements ReactiveSingler<T> {
	
	public static final String REACTIVE_CONTEXT = "reactive_context";
	public static final String INPUT_METADATA = "input_metadata";
	public static final String OUTPUT_METADATA = "output_metadata";
	
	@Getter
	private Mono<T> mono;
	
	public SpringReactiveSingler(@NonNull Mono<T> mono) {
		this.mono = mono.contextWrite(ctx -> {
			Context fctx = ctx;
			
			if(!ctx.hasKey(REACTIVE_CONTEXT)) {
				fctx = fctx.put(REACTIVE_CONTEXT, new ReactiveContext());
			}
			
			return fctx;
		});
	}

	public static <T> SpringReactiveSingler<T> just(T value) {
		return new SpringReactiveSingler<>(Mono.justOrEmpty(value));
	}
	
	public static SpringReactiveSingler<Void> empty() {
		return new SpringReactiveSingler<>(Mono.empty());
	}
	
	public static <T> SpringReactiveSingler<T> error(Supplier<? extends Throwable> error) {
		return new SpringReactiveSingler<T>(Mono.error(error));
	}

	@Override
	public ReactiveSingler<T> operation(Consumer<T> cons) {
		return new SpringReactiveSingler<>(mono.doOnNext(cons));
	}
	
	@Override
	public <R> ReactiveSingler<R> map(Function<T, R> mapper) {
		return new SpringReactiveSingler<>(mono.map(mapper));
	}

	@Override
	public <R> ReactiveSingler<R> flatMap(Function<T, ReactiveSingler<R>> mapper) {
		Mono<R> mono = this.mono.flatMap(t -> {
			SpringReactiveSingler<R> singler = (SpringReactiveSingler<R>) mapper.apply(t);
			
			return singler.getMono();
		});
		
		return new SpringReactiveSingler<>(mono);
	}

	@Override
	public <R> ReactiveStream<R> flatMapMany(Function<T, ReactiveStream<R>> mapper) {
		Flux<R> flux = this.mono.flatMapMany(t -> {
			SpringReactiveStream<R> stream = (SpringReactiveStream<R>) mapper.apply(t);
			
			return stream.getFlux();
		});
		
		return new SpringReactiveStream<>(flux);
	}

	@Override
	public ReactiveSingler<T> filter(Predicate<T> predicate) {
		return new SpringReactiveSingler<>(mono.filter(predicate));
	}

	@Override
	public <R> ReactiveStream<R> toStream(Function<ReactiveSingler<T>, ReactiveStream<R>> toStream) {
		return (SpringReactiveStream<R>) toStream.apply(this);
	}

	@Override
	public <R> ReactiveSingler<R> then(ReactiveSingler<R> singler) {
		SpringReactiveSingler<R> springSingler = (SpringReactiveSingler<R>) singler;
		
		return new SpringReactiveSingler<R>(this.mono.then(springSingler.getMono()));
	}

	@Override
	public <R> ReactiveStream<R> thenMany(ReactiveStream<R> stream) {
		SpringReactiveStream<R> springStream = (SpringReactiveStream<R>) stream;

	    return new SpringReactiveStream<>(mono.thenMany(springStream.getFlux()));
	}
	
	@Override
	public ReactiveSingler<T> ifEmpty(ReactiveSingler<T> singler) {
		SpringReactiveSingler<T> springSingler = (SpringReactiveSingler<T>) singler;
		
		return this.mono.switchIfEmpty(springSingler.getMono())
				.as(SpringReactiveSingler::new);
	}

	@Override
	public <R> ReactiveSingler<R> as(Function<ReactiveSingler<T>, ? extends ReactiveSingler<R>> singler) {
		return singler.apply(this);
	}

	@Override
	public ReactiveSingler<T> publishOn() {
		return new SpringReactiveSingler<>(
				mono.publishOn(Schedulers.boundedElastic())
				);
	}
	
	@Override
	public ReactiveSingler<T> onErrorResume(Function<Throwable, ReactiveSingler<T>> fallback) {
		return mono.onErrorResume(t -> {
			SpringReactiveSingler<T> singler = (SpringReactiveSingler<T>) fallback.apply(t);
			
			return singler.mono;
		})
		.as(SpringReactiveSingler::new);
	}

	@Override
	public ReactiveSingler<T> doOnError(Consumer<Throwable> cons) {
		return mono.doOnError(cons).as(SpringReactiveSingler::new);
	}
	
	@Override
	public Optional<T> get() {
		return this.mono.blockOptional();
	}

	@Override
	public SinglerContextBuilder getBuilder() {
		return new SpringSinglerContextBuilder();
	}

	@Override
	public StreamContextBuilder getStreamBuilder() {
		return new SpringStreamContextBuilder();
	}

	@Override
	public <U> ReactiveSingler<T> contextWriter(Consumer<ReactiveContext> context) {
		Mono<T> mono = this.mono.contextWrite(ctx -> {
	        ReactiveContext reactCtx = ctx.get(REACTIVE_CONTEXT);

	        context.accept(reactCtx);

	        return ctx.put(REACTIVE_CONTEXT, reactCtx);
	    });
		
		return new SpringReactiveSingler<T>(mono);
	}

	@Override
	public ReactiveSingler<T> contextWriter(BiConsumer<T, ReactiveContext> context) {
		Mono<T> mono = this.mono.flatMap(v -> {
				return Mono.just(v)
						.contextWrite(wctx -> {
							ReactiveContext reactCtx = wctx.get(REACTIVE_CONTEXT);
							context.accept(v, reactCtx);
							return wctx.put(REACTIVE_CONTEXT, reactCtx);
						});
			});
		
		return new SpringReactiveSingler<T>(mono);
	}
	
	
	public static class SpringSinglerContextBuilder implements SinglerContextBuilder {

		@Override
		public <U> ReactiveSingler<U> build(U value) {
			return SpringReactiveSingler.just(value);
		}
		
		@Override
		public StreamContextBuilder stream() {
			return new SpringStreamContextBuilder();
		}

		@Override
		public ReactiveSingler<Void> empty() {
			return SpringReactiveSingler.empty();
		}
		
		@Override
		public <U> ReactiveSingler<U> error(Supplier<? extends Throwable> error) {
			return SpringReactiveSingler.error(error);
		}

		@SuppressWarnings("unchecked")
		@Override
		public <R> ReactiveSingler<R> context(Function<ReactiveContext, ? extends ReactiveSingler<R>> context) {
			return Mono.deferContextual(ctx -> {
				ReactiveContext reactCtx = ctx.get(REACTIVE_CONTEXT);
				
				SpringReactiveSingler<R> result = (SpringReactiveSingler<R>) context.apply(
						new UnmodifiableReactiveContext(reactCtx)
						);

				return result.getMono();
			}).as(SpringReactiveSingler::new);
		}
		
		@SuppressWarnings("unchecked")
		@Override
		public <R> ReactiveSingler<R> inputMetadata(Function<InputMetadata, ? extends ReactiveSingler<R>> metadata) {
			return Mono.deferContextual(ctx -> {
				InputMetadata meta = ctx.get(INPUT_METADATA);
				
				SpringReactiveSingler<R> result = (SpringReactiveSingler<R>) metadata.apply(meta);

				return result.getMono();
			}).as(SpringReactiveSingler::new);
		}
		
		@SuppressWarnings("unchecked")
		@Override
		public <R> ReactiveSingler<R> outputMetadata(Function<OutputMetadata, ? extends ReactiveSingler<R>> metadata) {
			return Mono.deferContextual(ctx -> {
				OutputMetadata meta = ctx.get(OUTPUT_METADATA);
				
				SpringReactiveSingler<R> result = (SpringReactiveSingler<R>) metadata.apply(meta);

				return result.getMono();
			}).as(SpringReactiveSingler::new);
		}

	}

}
