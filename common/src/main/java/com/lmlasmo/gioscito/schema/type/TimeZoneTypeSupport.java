package com.lmlasmo.gioscito.schema.type;

import com.lmlasmo.gioscito.schema.type.support.TimeZoneContentParserFactory;
import com.lmlasmo.gioscito.schema.type.support.TimeZoneTypeParser;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;

@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class TimeZoneTypeSupport {
	
	public static TimeZoneTypeParser typeParser() {
		return new TimeZoneTypeParser();
	}
	
	public static TimeZoneContentParserFactory contentParserFactory() {
		return new TimeZoneContentParserFactory();
	}

}
