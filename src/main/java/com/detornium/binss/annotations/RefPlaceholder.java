package com.detornium.binss.annotations;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

@Retention(RetentionPolicy.RUNTIME)
@Target({ElementType.FIELD, ElementType.TYPE_USE})
public @interface RefPlaceholder {
    String value();
    Type type() default Type.REFERENCE;
    public enum Type {
        REFERENCE,
        VALUE
    }
}
