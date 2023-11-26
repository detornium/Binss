package com.detornium.binss.annotations;

import java.lang.annotation.Retention;
import java.lang.annotation.Target;

@Retention(java.lang.annotation.RetentionPolicy.RUNTIME)
@Target({java.lang.annotation.ElementType.FIELD})
@SerializedBy(com.detornium.binss.serializers.EnumSerializer.class)
public @interface EnumType {
    Type value();
    int length() default 0;

    ValueRetrieval valueRetrieval() default ValueRetrieval.ORDINAL;
    String valueRetrievalMethod() default "";
    String lookupMethod() default "";

    public enum ValueRetrieval {
        ORDINAL, NAME, LOOKUP
    }

    @Retention(java.lang.annotation.RetentionPolicy.RUNTIME)
    @Target({java.lang.annotation.ElementType.FIELD, java.lang.annotation.ElementType.METHOD})
    public @interface Value {
    }

    @Retention(java.lang.annotation.RetentionPolicy.RUNTIME)
    @Target({java.lang.annotation.ElementType.METHOD})
    public @interface Lookup {
    }
}
