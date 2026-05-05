package com.lmlasmo.gioscito.core.flow.filter;

import java.util.List;

public abstract class TopFilterChain extends FilterChain {

	public TopFilterChain(List<? extends Filter> filters) {
		super(filters);
	}

}
