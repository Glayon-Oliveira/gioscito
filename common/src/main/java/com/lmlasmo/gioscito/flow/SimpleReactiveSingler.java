package com.lmlasmo.gioscito.flow;

import java.util.Optional;
import java.util.function.BiConsumer;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.Predicate;
import java.util.function.Supplier;
import java.util.stream.Stream;

import com.lmlasmo.gioscito.core.flow.FlowException;
import com.lmlasmo.gioscito.core.flow.InputMetadata;
import com.lmlasmo.gioscito.core.flow.OutputMetadata;
import com.lmlasmo.gioscito.core.flow.ReactiveContext;
import com.lmlasmo.gioscito.core.flow.ReactiveContext.UnmodifiableReactiveContext;
import com.lmlasmo.gioscito.core.flow.ReactiveSingler;
import com.lmlasmo.gioscito.core.flow.ReactiveStream;
import com.lmlasmo.gioscito.core.flow.ReactiveStream.StreamContextBuilder;
import com.lmlasmo.gioscito.flow.SimpleReactiveStream.SimpleStreamBuilder;
import com.lmlasmo.gioscito.util.ParametizedType;

import lombok.Getter;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
public class SimpleReactiveSingler<T> implements ReactiveSingler<T> {
	
	@Getter
	@NonNull
	private ExecutionPipe pipe;
	
	public SimpleReactiveSingler() {
		this.pipe = meta -> meta;
	}
	
	public SimpleReactiveSingler(ExecutionMetadata metadata) {
		this.pipe = meta -> meta.merge(metadata);
	}
	
	@Override
	public SimpleReactiveSingler<T> operation(Consumer<T> cons) {
		ExecutionPipe pipe = meta -> {
			ExecutionMetadata previewsMeta = this.pipe.applySafe(meta);
			
			if(previewsMeta.getValue() != null && previewsMeta.getError() == null) {
				try {
					cons.accept(previewsMeta.getValue(new ParametizedType<T>()));
				}catch(Throwable e) {
					previewsMeta.setErrorIfNull(e);
					throw new ExecutionPipeException(e, previewsMeta);
				}
			}
			
			return previewsMeta;
		};
		
		return new SimpleReactiveSingler<>(pipe);
	}

	@Override
	public <R> SimpleReactiveSingler<R> map(Function<T, R> mapper) {
		ExecutionPipe pipe = meta -> {
			ExecutionMetadata previewsMeta = this.pipe.applySafe(meta);
			
			if(previewsMeta.getValue() != null && previewsMeta.getError() == null) {
				try {
					R value = mapper.apply(previewsMeta.getValue(new ParametizedType<T>()));
					
					if(value == null) {
						throw new NullPointerException("The mapper returned a null value");
					}
					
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
	public <R> SimpleReactiveSingler<R> flatMap(Function<T, ReactiveSingler<R>> mapper) {
		ExecutionPipe pipe = meta -> {
			ExecutionMetadata previewsMeta = this.pipe.applySafe(meta);
			
			try {
				T value = previewsMeta.getValue(new ParametizedType<T>());
				
				if(value != null && previewsMeta.getError() == null) {
					ReactiveSingler<R> mapperSingler = mapper.apply(value);
					
					ExecutionPipe mapperPipe = ((SimpleReactiveSingler<R>) mapperSingler).getPipe();
					
					previewsMeta = mapperPipe.apply(previewsMeta);
				}
			}catch(Throwable e) {
				previewsMeta.setError(e);
				throw new ExecutionPipeException(e, previewsMeta);
			}
			
			return previewsMeta;
		};
		
		return new SimpleReactiveSingler<>(pipe);
	}

	@Override
	public <R> SimpleReactiveStream<R> flatMapMany(Function<T, ReactiveStream<R>> mapper) {
		ExecutionPipe pipe = meta -> {
			ExecutionMetadata previewsMeta = this.pipe.applySafe(meta);
			
			try {
				T value = previewsMeta.getValue(new ParametizedType<T>());
				
				if(value != null && previewsMeta.getError() == null) {
					ExecutionPipe mapperPipe = ((SimpleReactiveStream<R>) mapper.apply(value)).getPipe();
					
					previewsMeta = mapperPipe.apply(previewsMeta);
				}else if(previewsMeta.getError() == null) {
					previewsMeta.setValue(Stream.empty());
				}
			}catch(Throwable e) {
				previewsMeta.setError(e);
				throw new ExecutionPipeException(e, previewsMeta);
			}
			
			return previewsMeta;
		};
		
		return new SimpleReactiveStream<>(pipe);
	}

	@Override
	public SimpleReactiveSingler<T> filter(Predicate<T> predicate) {
		ExecutionPipe pipe = meta -> {
			ExecutionMetadata previewsMeta = this.pipe.applySafe(meta);
			
			try {
				T value = previewsMeta.getValue(new ParametizedType<T>());
				
				if(value != null && previewsMeta.getError() == null && !predicate.test(value)) {
					previewsMeta.setValue(null);
				}
			}catch(Throwable e) {
				previewsMeta.setError(e);
				throw new ExecutionPipeException(e, previewsMeta);
			}
			
			return previewsMeta;
		};
		
		return new SimpleReactiveSingler<>(pipe);
	}

	@Override
	public <R> ReactiveStream<R> toStream(Function<ReactiveSingler<T>, ReactiveStream<R>> toStream) {
		return toStream.apply(this);
	}

	@Override
	public <R> SimpleReactiveSingler<R> then(ReactiveSingler<R> singler) {
		ExecutionPipe pipe = meta -> {
			ExecutionMetadata previewsMeta = this.pipe.applySafe(meta);
			previewsMeta.setValue(null);
			
			return ((SimpleReactiveSingler<R>) singler)
					.getPipe()
					.apply(previewsMeta);
		};
		
		return new SimpleReactiveSingler<>(pipe);
	}

	@Override
	public <R> SimpleReactiveStream<R> thenMany(ReactiveStream<R> stream) {
		ExecutionPipe pipe = meta -> {
			ExecutionMetadata previewsMeta = this.pipe.applySafe(meta);
			previewsMeta.setValue(null);
			
			return ((SimpleReactiveStream<R>) stream)
					.getPipe()
					.apply(previewsMeta);
		};
		
		return new SimpleReactiveStream<>(pipe);
	}

	@Override
	public SimpleReactiveSingler<T> ifEmpty(ReactiveSingler<T> singler) {
		ExecutionPipe pipe = meta -> {
			ExecutionMetadata previewsMeta = this.pipe.applySafe(meta);
			
			if(previewsMeta.getValue() == null) {
				ExecutionMetadata metd = ((SimpleReactiveSingler<T>) singler)
						.getPipe()
						.apply(previewsMeta);
				
				return metd;
			}
			
			return previewsMeta;
		};
		
		return new SimpleReactiveSingler<>(pipe);
	}

	@Override
	public <R> ReactiveSingler<R> as(Function<ReactiveSingler<T>, ? extends ReactiveSingler<R>> singler) {
		return singler.apply(this);
	}

	@Override
	public SimpleReactiveSingler<T> publishOn() {
		return this;
	}

	@Override
	public SimpleReactiveSingler<T> onErrorResume(Function<Throwable, ReactiveSingler<T>> fallback) {
		ExecutionPipe pipe = meta -> {
			ExecutionMetadata previewsMeta = this.pipe.applySafe(meta);
			
			Throwable error = previewsMeta.getError();
			
			if(error != null) {
				try {
					previewsMeta.setError(null);
					
					return ((SimpleReactiveSingler<T>) fallback.apply(error))
							.getPipe()
							.apply(previewsMeta);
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
	public SimpleReactiveSingler<T> doOnError(Consumer<Throwable> cons) {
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
		
		return new SimpleReactiveSingler<>(pipe);
	}

	@Override
	public <U> SimpleReactiveSingler<T> contextWriter(Consumer<ReactiveContext> context) {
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
		
		return new SimpleReactiveSingler<>(pipe);
	}

	@Override
	public SimpleReactiveSingler<T> contextWriter(BiConsumer<T, ReactiveContext> context) {
		ExecutionPipe pipe = meta -> {
			ExecutionMetadata previewsMeta = this.pipe.applySafe(meta);
			
			T value = previewsMeta.getValue(new ParametizedType<T>());
			
			if(value != null) {
				try {
					context.accept(value, previewsMeta.getContext());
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
	public Optional<T> get() {
		ExecutionMetadata execMeta = ExecutionMetadata.empty();
		execMeta = this.pipe.apply(execMeta);
		
		Throwable error = execMeta.getError();
		
		if(error instanceof FlowException ex) {
			throw ex;
		}else if(error != null) {
			throw new ExecutionPipeException(error, execMeta);
		}
		
		try {
			T value = execMeta.getValue(new ParametizedType<T>());
			return Optional.ofNullable(value);	
		}catch(Throwable e) {
			throw e;
		}
	}

	@Override
	public SinglerContextBuilder getBuilder() {
		return new SimpleReactiveBuilder();
	}

	@Override
	public StreamContextBuilder getStreamBuilder() {
		return new SimpleStreamBuilder();
	}
	
	@RequiredArgsConstructor
	public static class SimpleReactiveBuilder implements ReactiveSingler.SinglerContextBuilder {
		
		@Override
		public <U> SimpleReactiveSingler<U> build(U value) {
			ExecutionMetadata metadata = ExecutionMetadata.empty();
			metadata.setValue(value);
			
			return new SimpleReactiveSingler<>(metadata);
		}
		
		@Override
		public StreamContextBuilder stream() {
			return new SimpleReactiveStream.SimpleStreamBuilder();
		}

		@Override
		public <T> SimpleReactiveSingler<T> empty() {
			return new SimpleReactiveSingler<>(ExecutionMetadata.empty());
		}

		@Override
		public <T> SimpleReactiveSingler<T> error(Supplier<? extends Throwable> error) {
			ExecutionMetadata meta = ExecutionMetadata.empty();
			meta.setError(error.get());
			
			return new SimpleReactiveSingler<>(meta);
		}

		@SuppressWarnings("unchecked")
		@Override
		public <R> SimpleReactiveSingler<R> context(Function<ReactiveContext, ? extends ReactiveSingler<R>> context) {
			ExecutionPipe pipe = meta -> {
				try {
					SimpleReactiveSingler<R> singler = ((SimpleReactiveSingler<R>) context.apply(
							new UnmodifiableReactiveContext(meta.getContext())
							));
					
					return singler
							.getPipe()
							.apply(meta);
				}catch(Throwable e) {
					meta.setError(e);
				}
				
				return meta;
			};
			
			return new SimpleReactiveSingler<>(pipe);
		}

		@SuppressWarnings("unchecked")
		@Override
		public <R> SimpleReactiveSingler<R> inputMetadata(Function<InputMetadata, ? extends ReactiveSingler<R>> metadataFn) {
			ExecutionPipe pipe = meta -> {
				try {
					SimpleReactiveSingler<R> singler = ((SimpleReactiveSingler<R>) metadataFn.apply(
							meta.getInputMetadata()
							));
					
					return singler
							.getPipe()
							.apply(meta);
				}catch(Throwable e) {
					meta.setError(e);
				}
				
				return meta;
			};
			
			return new SimpleReactiveSingler<>(pipe);
		}

		@SuppressWarnings("unchecked")
		@Override
		public <R> SimpleReactiveSingler<R> outputMetadata(Function<OutputMetadata, ? extends ReactiveSingler<R>> metadataFn) {
			ExecutionPipe pipe = meta -> {
				try {
					SimpleReactiveSingler<R> singler = ((SimpleReactiveSingler<R>) metadataFn.apply(
							meta.getOutputMetadata()
							));
					
					return singler
							.getPipe()
							.apply(meta);
				}catch(Throwable e) {
					meta.setError(e);
				}
				
				return meta;
			};
			
			return new SimpleReactiveSingler<>(pipe);
		}
		
	}
	
}
