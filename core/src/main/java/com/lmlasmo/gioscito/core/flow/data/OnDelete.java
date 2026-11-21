package com.lmlasmo.gioscito.core.flow.data;

import com.lmlasmo.gioscito.core.flow.ReactiveSingler;

public interface OnDelete {

	ReactiveSingler<Long> on(ReactiveSingler<Long> delete);
	
}
