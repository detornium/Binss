package com.detornium.binss.serializers;

import com.detornium.binss.*;
import com.detornium.binss.io.BinaryInputStream;
import com.detornium.binss.io.BinaryOutputStream;

import java.io.IOException;
import java.lang.annotation.Annotation;
import java.util.List;
import java.util.function.Predicate;
import java.util.stream.Collectors;

public abstract class AbstractDelegateSerializer<T> extends AbstractSerializer<T> {
    private final Serializer<T> delegate;

    protected AbstractDelegateSerializer(BinssContext context, AnnotatedClass<T> annotatedClass, Class<? extends Annotation> handledAnnotationClass) {
        super(annotatedClass.getType());

        List<Annotation> annotations = annotatedClass.getAnnotations().stream()
                .filter(Predicate.not(handledAnnotationClass::isInstance)).collect(Collectors.toList());

        AnnotatedClass<T> delegateAnnotatedClass = new AnnotatedClass<>(annotatedClass.getType(), annotations, annotatedClass.getElementsClasses());

        delegate = context.getSerializerProvider().provide(delegateAnnotatedClass);
    }

    @Override
    public T read(DeserializationContext context, BinaryInputStream is) throws IOException {
        return delegate.read(context, is);
    }

    @Override
    public void write(SerializationContext context, BinaryOutputStream os, T obj) throws IOException {
        delegate.write(context, os, obj);
    }

}
