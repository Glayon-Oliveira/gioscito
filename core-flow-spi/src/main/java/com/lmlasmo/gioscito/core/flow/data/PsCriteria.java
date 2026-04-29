package com.lmlasmo.gioscito.core.flow.data;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import lombok.Getter;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
public class PsCriteria {
	
	@NonNull @Getter
	private String key;

	private List<PsCriteria> andCriteriaChain = new ArrayList<>();
	private List<PsCriteria> orCriteriaChain = new ArrayList<>();
	private LinkedHashMap<String, Object> criteria = new LinkedHashMap<>();
	
	public Map<String, Object> getCriteria() {
		return Collections.unmodifiableMap(criteria);
	}
	
	public List<PsCriteria> getAndCriteriaChain() {
		return Collections.unmodifiableList(andCriteriaChain);
	}
	
	public List<PsCriteria> getOrCriteriaChain() {
		return Collections.unmodifiableList(orCriteriaChain);
	}
	
	public PsCriteria and(PsCriteria other) {
		this.andCriteriaChain.add(other);
		return this;
	}

	public PsCriteria or(PsCriteria other) {
		this.orCriteriaChain.add(other);
		return this;
	}
	
	public PsCriteria eq(Object value) {
		this.criteria.put("$eq", value);
		return this;
	}
	
	public PsCriteria in(List<Object> values) {
		this.criteria.put("$in", values);
		return this;
	}

    public PsCriteria gt(Object value) {
        criteria.put("$gt", value);
        return this;
    }

    public PsCriteria gte(Object value) {
        criteria.put("$gte", value);
        return this;
    }

    public PsCriteria lt(Object value) {
        criteria.put("$lt", value);
        return this;
    }

    public PsCriteria lte(Object value) {
        criteria.put("$lte", value);
        return this;
    }

    public PsCriteria in(Collection<?> values) {
        criteria.put("$in", values);
        return this;
    }

    public PsCriteria nin(Collection<?> values) {
        criteria.put("$nin", values);
        return this;
    }

    public PsCriteria exists(boolean value) {
        criteria.put("$exists", value);
        return this;
    }

    public PsCriteria regex(String pattern) {
        criteria.put("$regex", pattern);
        return this;
    }

    public PsCriteria not() {
        Map<String, Object> notMap = new LinkedHashMap<>(criteria);
        criteria.clear();
        criteria.put("$not", notMap);
        return this;
    }
    
    public static PsCriteria where(String key) {
        return new PsCriteria(key);
    }
	
}
