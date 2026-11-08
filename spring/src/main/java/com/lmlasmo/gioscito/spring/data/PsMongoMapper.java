package com.lmlasmo.gioscito.spring.data;

import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.stream.Stream;

import org.springframework.data.domain.Sort;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.data.mongodb.core.query.UpdateDefinition;

import com.lmlasmo.gioscito.core.flow.content.update.UpdateContent;
import com.lmlasmo.gioscito.core.flow.data.PsCriteria;
import com.lmlasmo.gioscito.core.flow.data.PsQuery;
import com.lmlasmo.gioscito.core.flow.data.PsSort;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;

@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class PsMongoMapper {

    public static Query buildQuery(PsQuery psQuery) {
    	Query query = new Query();
    	
    	if(!psQuery.isEmpty()) {
    		Criteria criteria = buildCriteria(psQuery.getCriteria());
    		query.addCriteria(criteria);
    	}
    	
    	if (psQuery.getLimit() > 0) {
            query.limit((int) psQuery.getLimit());
        }
    	
        if (psQuery.getStart() > 0) {
        	if(query.isLimited()) {
        		query.skip((psQuery.getStart()-1)*query.getLimit());
        	}else {
        		query.skip(psQuery.getStart()-1);
        	}
        }

        if (psQuery.getSort() != null) {
            query.with(buildSort(psQuery.getSort()));
        }

        return query;
    }

    public static UpdateDefinition buildUpdate(UpdateContent update) {
    	return UpdateContentMapper.buildUpdate(update);
    }
    
    private static Criteria buildCriteria(PsCriteria ps) {
    	String key = ps.getKey().equals("id") ? "_id" : ps.getKey();
    	
        Criteria base = Criteria.where(key);

        for (Map.Entry<String, Object> entry : ps.getCriteria().entrySet()) {
            String op = entry.getKey();
            Object value = entry.getValue();

            switch (op) {
                case "$eq" -> base.is(value);
                case "$gt" -> base.gt(value);
                case "$gte" -> base.gte(value);
                case "$lt" -> base.lt(value);
                case "$lte" -> base.lte(value);
                case "$in" -> {
                	if(value instanceof Collection<?> values) {
                		base.in(values.toArray());
                	}else {
                		base.in();
                	}
                }
                case "$nin" -> {
                	if(value instanceof Collection<?> values) {
                		base.nin(values.toArray());
                	}else {
                		base.nin();
                	}
                }
                case "$exists" -> base.exists((Boolean) value);
                case "$regex" -> base.regex((String) value);

                case "$not" -> {
                    Map<String, Object> nested = castToMap(value);

                    for (Map.Entry<String, Object> nestedEntry : nested.entrySet()) {
                        String nestedOp = nestedEntry.getKey();
                        Object nestedValue = nestedEntry.getValue();

                        switch (nestedOp) {
                            case "$eq" -> base.not().is(nestedValue);
                            case "$gt" -> base.not().gt(nestedValue);
                            case "$gte" -> base.not().gte(nestedValue);
                            case "$lt" -> base.not().lt(nestedValue);
                            case "$lte" -> base.not().lte(nestedValue);
                            case "$in" -> base.not().in(nestedValue);
                            case "$nin" -> base.not().nin(nestedValue);
                            case "$regex" -> base.not().regex((String) nestedValue);
                            default -> throw new IllegalArgumentException(
                                "Operador não suportado dentro de $not: " + nestedOp
                            );
                        }
                    }
                }

                default -> throw new IllegalArgumentException("Operador não suportado: " + op);
            }
        }

        if (!ps.getAndCriteriaChain().isEmpty()) {
            List<Criteria> andList = ps.getAndCriteriaChain()
                    .stream()
                    .map(PsMongoMapper::buildCriteria)
                    .toList();

            base = new Criteria().andOperator(
                    Stream.concat(Stream.of(base), andList.stream())
                            .toArray(Criteria[]::new)
            );
        }

        if (!ps.getOrCriteriaChain().isEmpty()) {
            List<Criteria> orList = ps.getOrCriteriaChain()
                    .stream()
                    .map(PsMongoMapper::buildCriteria)
                    .toList();

            base = new Criteria().orOperator(
                    Stream.concat(Stream.of(base), orList.stream())
                            .toArray(Criteria[]::new)
            );
        }

        return base;
    }

    private static Sort buildSort(PsSort psSort) {
        Sort.Direction direction = psSort.isAsc()
                ? Sort.Direction.ASC
                : Sort.Direction.DESC;

        List<Sort.Order> orders = psSort.getProperties()
                .stream()
                .map(prop -> new Sort.Order(direction, prop))
                .toList();

        return Sort.by(orders);
    }

    @SuppressWarnings("unchecked")
    private static Map<String, Object> castToMap(Object value) {
        if (!(value instanceof Map)) {
            throw new IllegalArgumentException("Expected map in $not, but was: " + value);
        }
        return (Map<String, Object>) value;
    }
    
}
