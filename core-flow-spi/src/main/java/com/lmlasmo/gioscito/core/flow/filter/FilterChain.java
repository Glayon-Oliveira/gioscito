package com.lmlasmo.gioscito.core.flow.filter;

import java.util.List;

import com.lmlasmo.gioscito.core.flow.publisher.ReactiveSingler;

import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
@AllArgsConstructor(access = AccessLevel.PRIVATE)
public class FilterChain {
	
	@NonNull private List<? extends Filter> filters;
	
	private int index = 0;
	
	public <T> ReactiveSingler<T> doFilter(ReactiveSingler<T> publisher) {
		if(index < filters.size()) {
			Filter filter = filters.get(index);
			
			return filter.doFilter(publisher, new FilterChain(filters, index+1));
		}
		
		return publisher;
	}
	
}
