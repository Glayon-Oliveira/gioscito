package com.lmlasmo.gioscito.core.flow;

import com.lmlasmo.gioscito.core.content.Content;
import com.lmlasmo.gioscito.core.flow.crud.CreateHandler;
import com.lmlasmo.gioscito.core.flow.crud.DeleteHandler;
import com.lmlasmo.gioscito.core.flow.crud.FindHandler;
import com.lmlasmo.gioscito.core.flow.crud.UpdateHandler;
import com.lmlasmo.gioscito.core.flow.crud.update.UpdateContent;
import com.lmlasmo.gioscito.core.flow.publisher.ReactiveSingler;
import com.lmlasmo.gioscito.core.flow.publisher.ReactiveStream;

import lombok.NonNull;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
public class CollectionOperationHandler {
	
	@NonNull private CreateHandler create;
	@NonNull private UpdateHandler update;
	@NonNull private DeleteHandler delete;
	@NonNull private FindHandler find;
	
	public ReactiveSingler<Content> create(ReactiveSingler<Content> content) {
		return content.as(create::handle);
	}
	
	public <T> ReactiveSingler<Long> update(ReactiveSingler<UpdateContent> content) {
		return content.as(update::update);
	}
	
	public <T> ReactiveSingler<Content> updateById(ReactiveSingler<UpdateContent> content) {
		return content.as(update::updateById);
	}
	
	public ReactiveSingler<Long> deleteById(ReactiveSingler<String> singler) {
		return singler.as(delete::deleteById);
	}
	
	public ReactiveSingler<Long> delete(ReactiveSingler<Void> singler) {
		return singler.as(delete::delete);
	}
	
	public ReactiveSingler<Content> findById(ReactiveSingler<String> singler) {
		return singler.as(find::findById);
	}
	
	public ReactiveStream<Content> find(ReactiveSingler<Void> singler) {
		return singler.toStream(find::find);
	}
	
}
