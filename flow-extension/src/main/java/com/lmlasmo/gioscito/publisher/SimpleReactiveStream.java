package com.lmlasmo.gioscito.publisher;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Iterator;
import java.util.List;
import java.util.Spliterators;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.BiConsumer;
import java.util.function.BiFunction;
import java.util.function.BinaryOperator;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.Predicate;
import java.util.function.Supplier;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import java.util.stream.StreamSupport;

import com.lmlasmo.gioscito.core.flow.InputMetadata;
import com.lmlasmo.gioscito.core.flow.OutputMetadata;
import com.lmlasmo.gioscito.core.flow.publisher.ReactiveContext;
import com.lmlasmo.gioscito.core.flow.publisher.ReactiveContext.UnmodifiableReactiveContext;
import com.lmlasmo.gioscito.core.flow.publisher.ReactiveSingler;
import com.lmlasmo.gioscito.core.flow.publisher.ReactiveSingler.SinglerContextBuilder;
import com.lmlasmo.gioscito.core.flow.publisher.ReactiveStream;
import com.lmlasmo.gioscito.util.ParametizedType;

import lombok.Getter;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
public class SimpleReactiveStream<T> implements ReactiveStream<T> {

	@Getter
	@NonNull
	private ExecutionPipe pipe;
	
	public SimpleReactiveStream() {
		this.pipe = meta -> meta;
	}
	
	public SimpleReactiveStream(ExecutionMetadata metadata) {
		this.pipe = meta -> meta.merge(metadata);
	}

	@Override
	public ReactiveStream<T> operation(Consumer<T> cons) {
		ExecutionPipe pipe = meta -> {
			ExecutionMetadata previewsMeta = this.pipe.applySafe(meta);
			
			if(previewsMeta.getError() == null) {
				Stream<T> stream = previewsMeta.getValue(new ParametizedType<Stream<T>>())
						.peek(t -> {
							try {
								cons.accept(t);
							}catch(Throwable e) {
								previewsMeta.setErrorIfNull(e);
								throw new ExecutionPipeException(e, previewsMeta);
							}
						});
				
				previewsMeta.setValue(stream);
			}
			
			return previewsMeta;
		};
		
		return new SimpleReactiveStream<>(pipe);
	}

	@Override
	public <R> ReactiveStream<R> map(Function<T, R> mapper) {
		ExecutionPipe pipe = meta -> {
			ExecutionMetadata previewsMeta = this.pipe.applySafe(meta);
			
			if(previewsMeta.getError() == null) {
				Stream<R> stream = previewsMeta.getValue(new ParametizedType<Stream<T>>())
						.map(t -> {
							R value = null;
							
							if(previewsMeta.getError() == null) {
								try {
									value = mapper.apply(t);
									
									if(value == null) {
										throw new NullPointerException("The mapper returned a null value");
									}
								}catch(Throwable e) {
									previewsMeta.setErrorIfNull(e);
									throw new ExecutionPipeException(e, previewsMeta);
								}
							}
							
							return value;
						})
						.filter(v -> v != null);
				
				previewsMeta.setValue(stream);
			}
			
			return previewsMeta;
		};
		
		return new SimpleReactiveStream<>(pipe);
	}

	@Override
	public <R> ReactiveStream<R> flatMap(Function<T, ? extends ReactiveSingler<R>> mapper) {
		ExecutionPipe pipe = meta -> {
			ExecutionMetadata previewsMeta = this.pipe.applySafe(meta);
			
			if(previewsMeta.getError() == null) {
				Stream<R> stream = previewsMeta.getValue(new ParametizedType<Stream<T>>())
						.map(t -> {
							try {
								ReactiveSingler<R> mapperSingler = mapper.apply((T) t);
								
								ExecutionMetadata mappedMetadata = ((SimpleReactiveSingler<R>) mapperSingler)
										.getPipe()
										.apply(previewsMeta);
						
								return mappedMetadata.getValue(new ParametizedType<R>());
							}catch(Throwable e) {
								previewsMeta.setErrorIfNull(e);
								throw new ExecutionPipeException(e, previewsMeta);
							}
						});
				
				previewsMeta.setValue(stream);
			}
			
			return previewsMeta;
		};
		
		return new SimpleReactiveStream<>(pipe);
	}

	@Override
	public <R> ReactiveStream<R> concatMap(Function<T, ? extends ReactiveSingler<R>> mapper) {
		return flatMap(mapper);
	}

	@Override
	public ReactiveStream<T> filter(Predicate<T> predicate) {
		ExecutionPipe pipe = meta -> {
			ExecutionMetadata previewsMeta = this.pipe.applySafe(meta);
			
			if(previewsMeta.getError() == null) {
				Stream<T> stream = previewsMeta.getValue(new ParametizedType<Stream<T>>());
				
				stream = stream.filter(t -> {
					try {
						return predicate.test(t);
					}catch(Throwable e) {
						previewsMeta.setErrorIfNull(e);
						throw new ExecutionPipeException(e, previewsMeta);
					}
				});
			}
			
			return previewsMeta;
		};
		
		return new SimpleReactiveStream<>(pipe);
	}

	@Override
	public ReactiveStream<T> filterWhen(Function<T, ReactiveSingler<Boolean>> predicate) {
		ExecutionPipe pipe = meta -> {
			ExecutionMetadata previewsMeta = this.pipe.applySafe(meta);
			
			if(previewsMeta.getError() == null) {
				Stream<T> stream = previewsMeta.getValue(new ParametizedType<Stream<T>>())
						.filter(t -> {
							try {
								ExecutionMetadata mappedMetadata = ((SimpleReactiveSingler<Boolean>) predicate.apply(t))
										.getPipe()
										.apply(previewsMeta);
						
								return mappedMetadata.getValue(new ParametizedType<Boolean>());
							}catch(Throwable e) {
								previewsMeta.setError(e);
								throw new ExecutionPipeException(e, previewsMeta);
							}
						});
				
				previewsMeta.setValue(stream);
			}
			
			return previewsMeta;
		};
		
		return new SimpleReactiveStream<>(pipe);
	}

	@Override
	public ReactiveSingler<T> first() {
		ExecutionPipe pipe = meta -> {
			ExecutionMetadata previewsMeta = this.pipe.applySafe(meta);
			
			if(previewsMeta.getError() == null) {
				T value = previewsMeta.getValue(new ParametizedType<Stream<T>>())
						.findFirst()
						.orElse(null);
				
				previewsMeta.setValue(value);
			}
			
			return previewsMeta;
		};
		
		return new SimpleReactiveSingler<>(pipe);
	}

	@Override
	public <R> ReactiveSingler<R> toSingler(Function<List<T>, R> values) {
		ExecutionPipe pipe = meta -> {
			ExecutionMetadata previewsMeta = this.pipe.applySafe(meta);
			
			if(previewsMeta.getError() == null) {
				List<T> valueList = previewsMeta.getValue(new ParametizedType<Stream<T>>())
						.collect(Collectors.toList());
				
				R mappedValue = values.apply(valueList);
				
				previewsMeta.setValue(mappedValue);
			}
			
			return previewsMeta;
		};
		
		return new SimpleReactiveSingler<>(pipe);
	}

	@Override
	public ReactiveSingler<List<T>> toSingler() {
		ExecutionPipe pipe = meta -> {
			ExecutionMetadata previewsMeta = this.pipe.applySafe(meta);
			
			if(previewsMeta.getError() == null) {
				List<T> valueList = previewsMeta.getValue(new ParametizedType<Stream<T>>())
						.collect(Collectors.toList());
				
				previewsMeta.setValue(valueList);
			}
			
			return previewsMeta;
		};
		
		return new SimpleReactiveSingler<>(pipe);
	}

	@Override
	public <R> ReactiveSingler<R> then(ReactiveSingler<R> singler) {
		ExecutionPipe pipe = meta -> {
			ExecutionMetadata previewsMeta = this.pipe.applySafe(meta);
			
			previewsMeta.getValue(new ParametizedType<Stream<T>>()).forEach(t -> {});
			previewsMeta.setValue(null);
			
			return ((SimpleReactiveSingler<R>) singler)
					.getPipe()
					.apply(previewsMeta);
		};
		
		return new SimpleReactiveSingler<>(pipe);
	}

	@Override
	public <R> ReactiveStream<R> thenMany(ReactiveStream<R> stream) {
		ExecutionPipe pipe = meta -> {
			ExecutionMetadata previewsMeta = this.pipe.applySafe(meta);
			previewsMeta.getValue(new ParametizedType<Stream<T>>()).forEach(t -> {});
			previewsMeta.setValue(null);
			
			return ((SimpleReactiveStream<R>) stream)
					.getPipe()
					.apply(previewsMeta);
		};
		
		return new SimpleReactiveStream<>(pipe);
	}

	@Override
	public ReactiveStream<T> ifEmpty(ReactiveStream<T> stream) {
		ExecutionPipe pipe = meta -> {
			ExecutionMetadata previewsMeta = this.pipe.applySafe(meta);
			
			Stream<T> streamValue = previewsMeta.getValue(new ParametizedType<Stream<T>>());
			Iterator<T> iterator = streamValue.iterator();
			
			if(!iterator.hasNext()) {
				return ((SimpleReactiveStream<T>) stream)
						.getPipe()
						.apply(previewsMeta);
			}
			
			streamValue = StreamSupport.stream(
					Spliterators.spliteratorUnknownSize(iterator, 0),
		            false
		        );
			
			previewsMeta.setValue(streamValue);
			
			return previewsMeta;
		};
		
		return new SimpleReactiveStream<>(pipe);
	}

	@Override
	public ReactiveSingler<T> reduce(BinaryOperator<T> accumulator) {
		ExecutionPipe pipe = meta -> {
			ExecutionMetadata previewsMeta = this.pipe.applySafe(meta);
			
			if(previewsMeta.getError() == null) {
				try {
					T value = previewsMeta.getValue(new ParametizedType<Stream<T>>())
							.reduce(accumulator)
							.orElse(null);
					
					previewsMeta.setValue(value);
				}catch(Throwable e) {
					previewsMeta.setError(e);
					throw new ExecutionPipeException(e, previewsMeta);
				}
			}
			
			return previewsMeta;
		};
		
		return new SimpleReactiveSingler<>(pipe);
	}

	@Override
	public <U> ReactiveSingler<U> reduce(U identity, BiFunction<U, T, U> accumulator) {
		ExecutionPipe pipe = meta -> {
			ExecutionMetadata previewsMeta = this.pipe.applySafe(meta);
			
			if(previewsMeta.getError() == null) {
				try {
					Iterator<T> iterator = previewsMeta.getValue(new ParametizedType<Stream<T>>()).iterator();
					
					U result = identity;
					
					while(iterator.hasNext()) {
						T value = iterator.next();
						
						result = accumulator.apply(result, value);
					}
					
					previewsMeta.setValue(result);
				}catch(Throwable e) {
					previewsMeta.setError(e);
					throw new ExecutionPipeException(e, previewsMeta);
				}
			}
			
			return previewsMeta;
		};
		
		return new SimpleReactiveSingler<>(pipe);
	}

	@Override
	public <R> ReactiveStream<R> as(Function<ReactiveStream<T>, ? extends ReactiveStream<R>> stream) {
		return stream.apply(this);
	}

	@Override
	public ReactiveStream<T> publishOn() {
		return this;
	}

	@Override
	public ReactiveStream<T> onErrorResume(Function<Throwable, ReactiveStream<T>> fallback) {
		ExecutionPipe pipe = meta -> {
			ExecutionMetadata previewsMeta = this.pipe.applySafe(meta);
			
			Throwable error = previewsMeta.getError();
			
			if(error != null) {
				try {
					previewsMeta.setError(null);
					
					return ((SimpleReactiveStream<T>) fallback.apply(error))
							.getPipe()
							.apply(previewsMeta);
				}catch(Throwable e) {
					previewsMeta.setError(e);
					throw new ExecutionPipeException(e, previewsMeta);
				}
			}
			
			return previewsMeta;
		};
		
		return new SimpleReactiveStream<>(pipe);
	}

	@Override
	public ReactiveStream<T> doOnError(Consumer<Throwable> cons) {
		ExecutionPipe pipe = meta -> {
			ExecutionMetadata previewsMeta = this.pipe.applySafe(meta);
			
			Throwable error = previewsMeta.getError();
			
			if(error != null) {
				try {
					cons.accept(error);
				}catch(Throwable e) {
					previewsMeta.setError(e);
					throw new ExecutionPipeException(e, previewsMeta);
				}
			}
			
			return previewsMeta;
		};
		
		return new SimpleReactiveStream<>(pipe);
	}

	@Override
	public ReactiveStream<Index<T>> index() {
		ExecutionPipe pipe = meta -> {
			ExecutionMetadata previewsMeta = this.pipe.applySafe(meta);
			
			AtomicInteger cc = new AtomicInteger();
			
			Stream<Index<T>> stream = previewsMeta.getValue(new ParametizedType<Stream<T>>())
					.map(t -> {
						return new Index<T>(cc.getAndIncrement(), t);
					});
			
			previewsMeta.setValue(stream);
			
			return previewsMeta;
		};
		
		return new SimpleReactiveStream<>(pipe);
	}

	@Override
	public ReactiveStream<T> contextWriter(Consumer<ReactiveContext> context) {
		ExecutionPipe pipe = meta -> {
			ExecutionMetadata previewsMeta = this.pipe.applySafe(meta);
			
			try {
				context.accept(previewsMeta.getContext());
			}catch(Throwable e) {
				previewsMeta.setError(e);
				throw new ExecutionPipeException(e, previewsMeta);
			}
			
			return previewsMeta;
		};
		
		return new SimpleReactiveStream<>(pipe);
	}

	@Override
	public ReactiveStream<T> contextWriter(BiConsumer<T, ReactiveContext> context) {
		ExecutionPipe pipe = meta -> {
			ExecutionMetadata previewsMeta = this.pipe.applySafe(meta);
			
			if(previewsMeta.getError() == null) {
				try {
					Stream<T> stream = previewsMeta.getValue(new ParametizedType<Stream<T>>())
							.peek(t -> context.accept(t, previewsMeta.getContext()));
					
					previewsMeta.setValue(stream);
				}catch(Throwable e) {
					previewsMeta.setError(e);
					throw new ExecutionPipeException(e, previewsMeta);
				}
			}
			
			return previewsMeta;
		};
		
		return new SimpleReactiveStream<>(pipe);
	}

	@Override
	public StreamContextBuilder getBuilder() {
		return new SimpleStreamBuilder();
	}

	@Override
	public SinglerContextBuilder getSinglerBuilder() {
		return new SimpleReactiveSingler.SimpleReactiveBuilder();
	}

	public static class SimpleStreamBuilder implements ReactiveStream.StreamContextBuilder {

		@Override
		public <U> ReactiveStream<U> build(Iterable<U> values) {
			List<U> list = new ArrayList<>();
			Stream.Builder<U> stream = Stream.builder();
			values.forEach(stream::add);
			values.forEach(list::add);
			
			ExecutionMetadata meta = ExecutionMetadata.empty();
			meta.setValue(list.stream());

			return new SimpleReactiveStream<U>(meta);
		}

		@Override
		public SinglerContextBuilder singler() {
			return new SimpleReactiveSingler.SimpleReactiveBuilder();
		}

		@Override
		public ReactiveStream<Void> empty() {
			return build(Collections.emptyList());
		}

		@Override
		public <U> ReactiveStream<U> error(Supplier<? extends Throwable> error) {
			ExecutionMetadata meta = ExecutionMetadata.empty();
			meta.setError(error.get());

			return new SimpleReactiveStream<>(meta);
		}

		@SuppressWarnings("unchecked")
		@Override
		public <R> ReactiveStream<R> context(Function<ReactiveContext, ? extends ReactiveStream<R>> context) {
			ExecutionPipe pipe = meta -> {
				try {
					SimpleReactiveStream<R> singler = ((SimpleReactiveStream<R>) context.apply(
							new UnmodifiableReactiveContext(meta.getContext())
							));
					
					return singler.getPipe().apply(meta);
				}catch(Throwable e) {
					meta.setErrorIfNull(e);
				}
				
				return meta;
			};
			
			return new SimpleReactiveStream<>(pipe);
		}

		@SuppressWarnings("unchecked")
		@Override
		public <R> ReactiveStream<R> inputMetadata(Function<InputMetadata, ? extends ReactiveStream<R>> metadataFn) {
			ExecutionPipe pipe = meta -> {
				try {
					SimpleReactiveStream<R> stream = ((SimpleReactiveStream<R>) metadataFn.apply(
							meta.getInputMetadata()
							));
					
					return stream.getPipe().apply(meta);
				}catch(Throwable e) {
					meta.setError(e);
				}
				
				return meta;
			};
			
			return new SimpleReactiveStream<>(pipe);
		}

		@SuppressWarnings("unchecked")
		@Override
		public <R> ReactiveStream<R> outputMetadata(Function<OutputMetadata, ? extends ReactiveStream<R>> metadataFn) {
			ExecutionPipe pipe = meta -> {
				try {
					SimpleReactiveStream<R> stream = ((SimpleReactiveStream<R>) metadataFn.apply(
							meta.getOutputMetadata()
							));
					
					return stream.getPipe().apply(meta);
				}catch(Throwable e) {
					meta.setError(e);
				}
				
				return meta;
			};
			
			return new SimpleReactiveStream<>(pipe);
		}

	}

}
