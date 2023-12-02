package com.detornium.binss.annotations;

import com.detornium.binss.serializers.NullTerminatedStringSerializer;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

@Retention(RetentionPolicy.RUNTIME)
@Target({ElementType.FIELD, ElementType.TYPE_USE})
@SerializedBy(NullTerminatedStringSerializer.class)
public @interface NullTerminatedStringType {
    int value() default -1;
}
