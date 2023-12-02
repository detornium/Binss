package com.detornium.binss.annotations;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

@Retention(RetentionPolicy.RUNTIME)
@Target({ElementType.FIELD, ElementType.TYPE_USE})
@SerializedBy(com.detornium.binss.serializers.EnumSerializer.class)
public @interface EnumType {
    Type value();

    int length() default 0;

    ValueRetrieval valueRetrieval() default ValueRetrieval.ORDINAL;

    String valueRetrievalMethod() default "";

    String lookupMethod() default "";

    enum ValueRetrieval {
        ORDINAL, NAME, LOOKUP
    }

    @Retention(RetentionPolicy.RUNTIME)
    @Target({ElementType.FIELD, ElementType.METHOD})
    @interface Value {
    }

    @Retention(RetentionPolicy.RUNTIME)
    @Target({ElementType.METHOD})
    @interface Lookup {
    }
}
