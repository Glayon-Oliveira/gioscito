package com.lmlasmo.gioscito.scheme.type;

import com.lmlasmo.gioscito.scheme.type.support.DateContentParserFactory;
import com.lmlasmo.gioscito.scheme.type.support.DateTypeParser;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;

@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class DateTypeSupport {
	
	public static DateTypeParser typeParser() {
		return new DateTypeParser();
	}
	
	public static DateContentParserFactory contentParserFactory() {
		return new DateContentParserFactory();
	}
	
}
