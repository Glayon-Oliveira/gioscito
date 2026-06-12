package com.lmlasmo.gioscito.schema.type;

import com.lmlasmo.gioscito.schema.type.support.URLContentParserFactory;
import com.lmlasmo.gioscito.schema.type.support.URLTypeParser;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;

@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class URLTypeSupport {
	
	public static URLTypeParser typeParser() {
		return new URLTypeParser();
	}
	
	public static URLContentParserFactory contentParserFactory() {
		return new URLContentParserFactory();
	}
	
}
