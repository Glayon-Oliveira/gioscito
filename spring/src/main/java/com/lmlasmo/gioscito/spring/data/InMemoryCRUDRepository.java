package com.lmlasmo.gioscito.spring.data;

import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Repository;

import com.lmlasmo.gioscito.core.flow.ReactiveSingler;
import com.lmlasmo.gioscito.core.flow.ReactiveStream;
import com.lmlasmo.gioscito.spring.publisher.SpringReactiveSingler.SpringSinglerContextBuilder;
import com.lmlasmo.gioscito.spring.publisher.SpringReactiveStream.SpringStreamContextBuilder;

@Repository
@Profile("inMemoryData")
public class InMemoryCRUDRepository extends com.lmlasmo.gioscito.flow.data.InMemoryCRUDRepository {

	@Override
	protected <T> ReactiveSingler<T> singler(T value) {
		return new SpringSinglerContextBuilder().build(value);
	}
	
	@Override
	protected <T> ReactiveStream<T> stream(Iterable<T> values) {
		return new SpringStreamContextBuilder().build(values);
	}
	
	@Override
	protected <T> ReactiveSingler<T> emptySingler() {
		return new SpringSinglerContextBuilder().empty();
	}
	
	@Override
	protected <T> ReactiveStream<T> emptyStream() {
		return new SpringStreamContextBuilder().empty();
	}
	
}
