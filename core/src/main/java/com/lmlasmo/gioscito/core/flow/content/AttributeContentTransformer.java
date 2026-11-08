package com.lmlasmo.gioscito.core.flow.content;

import com.lmlasmo.gioscito.core.flow.content.update.UpdateContent;

public interface AttributeContentTransformer {

	public Content transform(Content content);
	
	public UpdateContent transform(UpdateContent content);
	
}
