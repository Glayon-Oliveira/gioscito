package com.lmlasmo.gioscito.spring.data;

import java.util.HashMap;
import java.util.Map;

import org.bson.Document;
import org.bson.types.ObjectId;
import org.springframework.context.annotation.Profile;
import org.springframework.data.mongodb.core.FindAndModifyOptions;
import org.springframework.data.mongodb.core.ReactiveMongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.data.mongodb.core.query.UpdateDefinition;
import org.springframework.stereotype.Repository;

import com.lmlasmo.gioscito.core.flow.ReactiveSingler;
import com.lmlasmo.gioscito.core.flow.ReactiveStream;
import com.lmlasmo.gioscito.core.flow.content.Content;
import com.lmlasmo.gioscito.core.flow.content.update.UpdateContent;
import com.lmlasmo.gioscito.core.flow.data.CRUDRepository;
import com.lmlasmo.gioscito.core.flow.data.PsQuery;
import com.lmlasmo.gioscito.spring.publisher.SpringReactiveSingler;
import com.lmlasmo.gioscito.spring.publisher.SpringReactiveStream;

import lombok.AllArgsConstructor;
import lombok.NonNull;

@Repository
@Profile("!inMemoryData")
@AllArgsConstructor
public class MongoRepository implements CRUDRepository {
	
	@NonNull private ReactiveMongoTemplate template;
	
	@Override
	public ReactiveSingler<Content> save(String collectionName, Content content) {
		return template.save(new HashMap<>(content.toMap()), collectionName)
				.map(this::normalize)
				.as(SpringReactiveSingler::new);
	}
	
	@Override
	public ReactiveSingler<Content> updateById(String collectionName, String id, UpdateContent update) {
		Query query = Query.query(Criteria.where("_id").is(id));
		
		UpdateDefinition definition = PsMongoMapper.buildUpdate(update);
		
		if(definition == null) {
			return template.findById(id, Document.class, collectionName)
					.map(this::normalize)
					.as(SpringReactiveSingler::new);
		}
		
		return template.findAndModify(
				query, definition,
				FindAndModifyOptions.options().returnNew(true),
				Document.class, collectionName
				)
				.map(this::normalize)
				.as(SpringReactiveSingler::new);
	}

	@Override
	public ReactiveSingler<Long> update(String collectionName, PsQuery psQuery, UpdateContent update) {
		Query query = PsMongoMapper.buildQuery(psQuery);
		
		UpdateDefinition definition = PsMongoMapper.buildUpdate(update);
		
		if(definition == null) {
			return SpringReactiveSingler.just(0L);
		}
		
		return template.updateMulti(query, definition, collectionName)
				.map(u -> u.getModifiedCount())
				.as(SpringReactiveSingler::new);
	}

	public ReactiveSingler<Long> delete(String collectionName, PsQuery psQuery) {
		Query query = PsMongoMapper.buildQuery(psQuery);
		
		return template.remove(query, collectionName)
				.map(d -> d.getDeletedCount())
				.as(SpringReactiveSingler::new);
	}

	@Override
	public ReactiveSingler<Long> deleteById(String collectionName, String id) {
		Query query = Query.query(Criteria.where("_id").is(id));
		
		return template.remove(query, collectionName)
				.map(d -> d.getDeletedCount())
				.as(SpringReactiveSingler::new);
	}
	
	@Override
	public ReactiveStream<Content> find(String collectionName, PsQuery psQuery) {
		Query query = PsMongoMapper.buildQuery(psQuery);
		
		return template.find(query, Document.class, collectionName)
				.map(this::normalize)
				.as(SpringReactiveStream::new);
	}

	@Override
	public ReactiveSingler<Content> findById(String collectionName, String id) {
		return template.findById(id, Document.class, collectionName)
				.map(this::normalize)
				.as(SpringReactiveSingler::new);
	}
	
	@Override
	public ReactiveSingler<Boolean> exists(String collectionName, PsQuery psQuery) {
		Query query = PsMongoMapper.buildQuery(psQuery);
		
		return template.exists(query, collectionName)
				.as(SpringReactiveSingler::new);
	}
	
	private Content normalize(Map<String, Object> map) {
	    Object id = map.remove("_id");

	    if(id instanceof ObjectId oid) {
	        map.put("id", oid.toHexString());
	    }else if(id != null) {
	    	map.put("id", id.toString());
	    }

	    return new Content(map);
	}

}
