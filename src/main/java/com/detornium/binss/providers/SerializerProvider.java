package com.detornium.binss.providers;

import com.detornium.binss.Annotations;
import com.detornium.binss.BinssContext;
import com.detornium.binss.Serializer;
import com.detornium.binss.annotations.DynamicType;
import com.detornium.binss.annotations.SerializedBy;
import com.detornium.binss.serializers.*;

import java.lang.annotation.Annotation;
import java.lang.reflect.Constructor;
import java.lang.reflect.InvocationTargetException;
import java.util.Collection;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.stream.Stream;

public class SerializerProvider {
    /*
     * Bean without annotations, only class available => provider.provide(Bean.class) => provider.provide(Bean.class, BeanSerializer.class, Collections.emptyMap())
     * public class Bean {
     *
     * 		@NullTerminatedStringType(10) // Object class, Serializer class and annotations available => provider.provide(String.class, NullTernimatedStringSerializer.class, Map.of("value", 10))
     * 		private String name;
     *
     * 		@UnsignedIntType // Serializer Object class and Serializer class available provider.provide(Long.class, UnsignedIntSerializer.class, Collections.emptyMap())
     * 		private long number;
     *
     * 		@SequenceLength(10) // Collection class and length annotation available
     * 		@NullTerminatedStringType(8) // Serializer class, entity class and annotations available
     * 		private List<String> strings;
     *
     * 		@SequenceLength(10) // Length parameter available
     * 		@NullTerminatedStringType(8) // Object class, element class, Serializer class and annotations available
     * 		private String [] stringsArray;
     * }
     *
     */

    private final BinssContext context;

    public SerializerProvider(BinssContext context) {
        this.context = context;
    }

    public <T> Serializer<T> provide(Class<T> clazz) {
        return provide(clazz, null);
    }

    public <T> Serializer<T> provide(Class<T> clazz, Annotations annotations) {
        Objects.requireNonNull(clazz);
        Optional<Annotation> dynamicType = Optional.ofNullable(annotations).flatMap(a -> a.getAnnotationByClass(DynamicType.class));

        if (clazz.isArray()) {
            return new ArraySerializer<>(this, clazz, annotations);
        } else if (dynamicType.isPresent()) {
            return new DynamicTypeSerializer<>(context, clazz, annotations);
        } else {
            Annotation annotation = null;
            SerializedBy serializedBy = null;

            // searching for serializer annotation in given annotations
            Optional<Annotation> serializerAnnotation = Optional.ofNullable(annotations).flatMap(a -> a.getAnnotationAnnotatedBy(SerializedBy.class));
            if (serializerAnnotation.isPresent()) {
                annotation = serializerAnnotation.get();
                serializedBy = annotation.annotationType().getAnnotation(SerializedBy.class);
            } else {
                serializedBy = Optional.ofNullable(annotations).flatMap(a -> a.getAnnotationByClass(SerializedBy.class)).orElse(null);
            }

            // searching for serializer annotation in class annotations
            if (serializedBy == null) {
                serializerAnnotation = Stream.of(clazz.getAnnotations()).filter(a -> a.annotationType().isAnnotationPresent(SerializedBy.class)).findFirst();
                if (serializerAnnotation.isPresent()) {
                    annotation = serializerAnnotation.get();
                    serializedBy = annotation.annotationType().getAnnotation(SerializedBy.class);
                } else {
                    serializedBy = clazz.getAnnotation(SerializedBy.class);
                }
            }

            if (serializedBy == null) {
                return new BeanSerializer<>(this, clazz);
            }

            try {
                Constructor<Serializer<T>> constructor = (Constructor<Serializer<T>>) serializedBy.value().getConstructor(BinssContext.class, Class.class, Annotations.class);
                return constructor.newInstance(context, clazz, annotation == null ? new Annotations() : new Annotations(annotation));
            } catch (NoSuchMethodException | InstantiationException | IllegalAccessException |
                     InvocationTargetException e) {
                throw new RuntimeException(e);
            }
        }
    }

    public <E, T extends Collection<E>> Serializer<T> provide(Class<T> clazz, Class<E> elementClazz) {
        return provide(clazz, elementClazz, null);
    }

    public <E, T extends Collection<E>> Serializer<T> provide(Class<T> clazz, Class<E> elementClazz, Annotations annotations) {
        Objects.requireNonNull(clazz);
        Objects.requireNonNull(elementClazz);

        return new CollectionSerializer<>(this, clazz, elementClazz, annotations);
    }

    public <K, V, T extends Map<K, V>> Serializer<T> provide(Class<T> clazz, Annotations classAnnotations,
                                                             Class<K> keyClass, Annotations keyAnnotations,
                                                             Class<V> valueClass, Annotations valueAnnotations) {
        Objects.requireNonNull(clazz);
        Objects.requireNonNull(keyClass);
        Objects.requireNonNull(valueClass);

        Objects.requireNonNull(keyAnnotations);
        Objects.requireNonNull(valueAnnotations);

        return new MapSerializer<>(this, clazz, classAnnotations, keyClass, keyAnnotations, valueClass, valueAnnotations);
    }
}
