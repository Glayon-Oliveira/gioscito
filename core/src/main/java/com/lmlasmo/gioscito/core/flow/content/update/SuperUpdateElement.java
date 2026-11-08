package com.lmlasmo.gioscito.core.flow.content.update;

public interface SuperUpdateElement<P extends UpdateElement<?>, O extends P> extends UpdateElement<P> {

	public O getSubElement();
	
}
