package com.lmlasmo.gioscito.schema.type;

import com.lmlasmo.gioscito.schema.type.support.DateTimeContentParserFactory;
import com.lmlasmo.gioscito.schema.type.support.DateTimeTypeParser;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;

@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class DateTimeTypeSupport {
	
	public static DateTimeTypeParser typeParser() {
		return new DateTimeTypeParser();
	}
	
	public static DateTimeContentParserFactory contentParserFactory() {
		return new DateTimeContentParserFactory();
	}
	
}
