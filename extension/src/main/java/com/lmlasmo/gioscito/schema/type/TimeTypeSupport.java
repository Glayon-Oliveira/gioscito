package com.lmlasmo.gioscito.schema.type;

import com.lmlasmo.gioscito.schema.type.support.TimeContentParserFactory;
import com.lmlasmo.gioscito.schema.type.support.TimeTypeParser;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;

@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class TimeTypeSupport {
	
	public static TimeTypeParser typeParser() {
		return new TimeTypeParser();
	}
	
	public static TimeContentParserFactory contentParserFactory() {
		return new TimeContentParserFactory();
	}
	
}
