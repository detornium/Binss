package com.detornium.binss.annotations;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

@Retention(RetentionPolicy.RUNTIME)
@Target(ElementType.TYPE_USE)
public @interface Offset {
    int value() default 0;

    /**
     * Name of the reference to use as offset during reading or to store field offset during writing
     *
     * @return
     */
    String ref();
}
