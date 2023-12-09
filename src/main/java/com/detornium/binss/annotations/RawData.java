package com.detornium.binss.annotations;

import com.detornium.binss.serializers.RawDataSerializer;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

@Retention(RetentionPolicy.RUNTIME)
@Target(ElementType.TYPE_USE)
@SerializedBy(RawDataSerializer.class)
public @interface RawData {
    int VALUE_NOT_SET = -1;
    String NO_REFERENCE = "";

    int length() default VALUE_NOT_SET;

    String lengthRef() default NO_REFERENCE;
}
