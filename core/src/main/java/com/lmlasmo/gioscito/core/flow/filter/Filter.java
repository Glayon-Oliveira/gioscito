package com.lmlasmo.gioscito.core.flow.filter;

import com.lmlasmo.gioscito.core.flow.ReactiveSingler;

public interface Filter {

    <T> ReactiveSingler<T> doFilter(ReactiveSingler<T> singler, FilterChain chain);
	
}
