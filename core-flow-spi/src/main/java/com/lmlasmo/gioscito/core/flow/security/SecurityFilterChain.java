package com.lmlasmo.gioscito.core.flow.security;

import java.util.List;

import com.lmlasmo.gioscito.core.flow.filter.FilterChain;
import com.lmlasmo.gioscito.core.flow.publisher.ReactiveSingler;

import lombok.NonNull;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
public class SecurityFilterChain {

	@NonNull private List<SecurityFilter> filters;
	
	public <T> ReactiveSingler<T> doFilter(ReactiveSingler<T> publisher) {
		FilterChain filterChain = new FilterChain(filters);
		
		return filterChain.doFilter(publisher);
	}
	
}
