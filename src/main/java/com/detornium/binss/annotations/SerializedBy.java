package com.detornium.binss.annotations;

import com.detornium.binss.Serializer;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * Specifies serializer implementation which will be used for
 * serialization/deserialization. In case if applied to collection or array type
 * - specifies implementation for element serialization/deserialization. Can be
 * applied to annotation, field or class.
 */
@Retention(RetentionPolicy.RUNTIME)
@Target({ElementType.TYPE, ElementType.FIELD, ElementType.ANNOTATION_TYPE, ElementType.TYPE_USE})
public @interface SerializedBy {
    Class<? extends Serializer> value();
}
