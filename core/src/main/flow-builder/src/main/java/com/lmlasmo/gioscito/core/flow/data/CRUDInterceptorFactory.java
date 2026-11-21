package com.lmlasmo.gioscito.core.flow.data;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

@Retention(RetentionPolicy.RUNTIME)
@Target(ElementType.TYPE)
public @interface CRUDInterceptorFactory {

	CRUDOperationType[] value();
	
	boolean onlyCRUD() default false;
	
}
