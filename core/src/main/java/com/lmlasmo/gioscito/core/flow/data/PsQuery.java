package com.lmlasmo.gioscito.core.flow.data;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import lombok.Setter;

@Getter
@RequiredArgsConstructor
@NoArgsConstructor
public class PsQuery {

	@Setter private long limit = -1;
	@Setter private long start = 0;
	@Setter private PsSort sort;
	
	@NonNull private PsCriteria criteria;
	
	public PsQuery limit(long limit) {
        this.limit = limit;
        return this;
    }

    public PsQuery start(long start) {
        this.start = start;
        return this;
    }

    public PsQuery sort(PsSort sort) {
        this.sort = sort;
        return this;
    }
    
    public boolean isEmpty() {
    	return criteria == null;
    }

    public static PsQuery of(PsCriteria criteria) {
        return new PsQuery(criteria);
    }
    
    public static PsQuery empty() {
    	return new PsQuery();
    }
	
}
