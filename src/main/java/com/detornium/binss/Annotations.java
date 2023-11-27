package com.detornium.binss;

import java.lang.annotation.Annotation;
import java.util.*;
import java.util.function.Predicate;
import java.util.stream.Collectors;

public class Annotations {
    private final Map<Class<? extends Annotation>, List<Annotation>> annotationsMap;
    private final List<Annotation> annotations;

    public Annotations(Annotation... annotations) {
        this(Arrays.asList(annotations));
    }

    public Annotations(Collection<Annotation> annotations) {
        this.annotations = new ArrayList<>(annotations);
        this.annotationsMap = this.annotations.stream().collect(Collectors.groupingBy(Annotation::annotationType));
    }

    @SuppressWarnings("unchecked")
    public <T extends Annotation> List<T> getAnnotationsByClass(Class<T> annotationClass) {
        return (List<T>) annotationsMap.getOrDefault(annotationClass, Collections.emptyList());
    }

    public List<Annotation> getAnnotationsAnnotatedBy(Class<? extends Annotation> annotatedByClass) {
        return annotations.stream().filter(a -> a.annotationType().isAnnotationPresent(annotatedByClass)).collect(Collectors.toList());
    }

    public Optional<Annotation> getAnnotationAnnotatedBy(Class<? extends Annotation> annotatedByClass) {
        return annotations.stream().filter(a -> a.annotationType().isAnnotationPresent(annotatedByClass)).findFirst();
    }

    public <T extends Annotation> Optional<T> getAnnotationByClass(Class<T> annotationClass) {
        List<T> annotationsByClass = getAnnotationsByClass(annotationClass);
        return annotationsByClass.stream().findFirst();
    }

    public List<Annotation> getAnnotations(Predicate<Annotation> predicate) {
        return annotations.stream().filter(predicate).collect(Collectors.toList());
    }

    public List<Annotation> getAnnotations() {
        return Collections.unmodifiableList(annotations);
    }
}
