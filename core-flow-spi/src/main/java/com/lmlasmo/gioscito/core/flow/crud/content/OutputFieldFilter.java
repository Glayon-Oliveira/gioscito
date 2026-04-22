package com.lmlasmo.gioscito.core.flow.crud.content;

import java.util.Map.Entry;
import java.util.Set;
import java.util.stream.Collectors;

import com.lmlasmo.gioscito.core.content.Content;
import com.lmlasmo.gioscito.core.flow.publisher.ReactivePublisher;
import com.lmlasmo.gioscito.core.flow.publisher.ReactiveSingler;
import com.lmlasmo.gioscito.core.flow.publisher.ReactiveStream;

import lombok.NonNull;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
public class OutputFieldFilter {

	@NonNull private Set<LockFieldCondition> conditions;
	
	@SuppressWarnings("unchecked")
	public <U extends ReactivePublisher<R>, R extends Content> U doFilter(U content) {
		if(content instanceof ReactiveSingler) {
			return (U) doFilter((ReactiveSingler<Content>) content);
		}
		
		return (U) doFilter((ReactiveStream<Content>) content);
	}
	
	private ReactiveSingler<Content> doFilter(ReactiveSingler<Content> content) {
		return content.map(c -> c.toMap().entrySet().stream()
					.filter(ey -> allow(ey.getKey()))
					.collect(Collectors.toMap(Entry::getKey, Entry::getValue))
				)
				.map(Content::new);
	}
	
	private ReactiveStream<Content> doFilter(ReactiveStream<Content> content) {
		return content.map(c -> c.toMap().entrySet().stream()
				.filter(ey -> allow(ey.getKey()))
				.collect(Collectors.toMap(Entry::getKey, Entry::getValue))
			)
			.map(Content::new);
	}
	
	private boolean allow(String key) {
		return conditions.stream().allMatch(l -> l.allow(key));
	}
	
}
