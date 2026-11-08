package com.lmlasmo.gioscito.core.flow.data;

import com.lmlasmo.gioscito.core.flow.ReactiveSingler;
import com.lmlasmo.gioscito.core.flow.ReactiveStream;
import com.lmlasmo.gioscito.core.flow.content.Content;
import com.lmlasmo.gioscito.core.flow.content.update.UpdateContent;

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
