package com.lmlasmo.gioscito.core.flow.filter;

import java.util.Set;

import com.lmlasmo.gioscito.core.flow.publisher.ReactiveSingler;

import lombok.NonNull;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
public class TopFilterDispatcher implements Filter {
	
	@NonNull private Set<? extends TopFilterChain> chains;
	
	@Override
	public <T> ReactiveSingler<T> doFilter(ReactiveSingler<T> singler, FilterChain chain) {
		ReactiveSingler<T> result = singler;
		
		for(FilterChain cChain: chains) {
			if(chain.equals(cChain)) continue;
			
			result = cChain.doFilter(result);
		}
		
		return chain.doFilter(result);
	}
	
}
