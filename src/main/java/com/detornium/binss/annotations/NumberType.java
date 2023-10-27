package com.detornium.binss.annotations;

import com.detornium.binss.serializers.NumberSerializer;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

@Retention(RetentionPolicy.RUNTIME)
@Target(ElementType.FIELD)
@SerializedBy(NumberSerializer.class)
public @interface NumberType {
    Type value();

    public static enum Type {
        SIGNED_BYTE,
        UNSIGNED_BYTE,
        SIGNED_SHORT,
        UNSIGNED_SHORT,
        SIGNED_INT,
        UNSIGNED_INT,
        SIGNED_LONG,
        FLOAT,
        DOUBLE
    }
}
