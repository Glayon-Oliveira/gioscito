package com.lmlasmo.gioscito.core.flow.data;

import com.lmlasmo.gioscito.core.content.Content;
import com.lmlasmo.gioscito.core.flow.crud.update.UpdateContent;
import com.lmlasmo.gioscito.core.flow.publisher.ReactiveSingler;
import com.lmlasmo.gioscito.core.flow.publisher.ReactiveStream;

public interface CRUDRepository {
	
	ReactiveSingler<Content> save(String collectionName, Content content);
	
	<T> ReactiveSingler<Content> updateById(String collectionName, String id, UpdateContent update);
	
	<T> ReactiveSingler<Long> update(String collectionName, PsQuery psQuery, UpdateContent update);
	
	ReactiveSingler<Long> delete(String collectionName, PsQuery psQuery);
	
	ReactiveSingler<Long> deleteById(String collectionName, String id);
	
	ReactiveSingler<Content> findById(String collectionName, String id);
	
	ReactiveStream<Content> find(String collectionName, PsQuery psQuery);
	
	ReactiveSingler<Boolean> exists(String collectionName, PsQuery psQuery);
	
}
