package com.detornium.binss.serializers;

import com.detornium.binss.AnnotatedClass;
import com.detornium.binss.BinssContext;
import com.detornium.binss.annotations.ImplementedBy;

public class ImplementedBySerializer<T> extends AbstractDelegateSerializer<T> {

    public ImplementedBySerializer(BinssContext context, AnnotatedClass<T> annotatedClass) {
        super(context, substituteAnnotatedClass(annotatedClass), ImplementedBy.class);
    }

    @SuppressWarnings("unchecked")
    private static <T> AnnotatedClass<T> substituteAnnotatedClass(AnnotatedClass<T> annotatedClass) {
        ImplementedBy implementedBy = annotatedClass.getAnnotationByClass(ImplementedBy.class)
                .orElseThrow(() -> new RuntimeException("No ImplementedBy annotation found"));

        Class<?> implementedByClass = implementedBy.value();

        if (!annotatedClass.getType().isAssignableFrom(implementedByClass)) {
            throw new RuntimeException("Incompatible types %s and %s".formatted(implementedByClass, annotatedClass.getType()));
        }

        return new AnnotatedClass<>((Class<T>) implementedByClass, annotatedClass.getAnnotations(), annotatedClass.getElementsClasses());
    }
}
