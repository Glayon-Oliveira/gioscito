package com.lmlasmo.gioscito.scheme.type;

import com.lmlasmo.gioscito.scheme.type.support.EmailContentParserFactory;
import com.lmlasmo.gioscito.scheme.type.support.EmailTypeParser;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;

@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class EmailTypeSupport {
	
	public static EmailTypeParser typeParser() {
		return new EmailTypeParser();
	}
	
	public static EmailContentParserFactory contentParserFactory() {
		return new EmailContentParserFactory();
	}
	
}
