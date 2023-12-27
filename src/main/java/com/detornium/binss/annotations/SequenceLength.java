package com.detornium.binss.annotations;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

@Retention(RetentionPolicy.RUNTIME)
@Target(ElementType.TYPE_USE)
public @interface SequenceLength {
    int VALUE_NOT_SET = -1;
    String NO_REFERENCE = "";

    int value() default VALUE_NOT_SET;

    String ref() default NO_REFERENCE;

    String expression() default "";
}
