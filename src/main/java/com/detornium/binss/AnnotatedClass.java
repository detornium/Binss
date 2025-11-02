/*
 * Copyright 2025 Taras Semaniv
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *     http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package com.detornium.binss;

import java.lang.annotation.Annotation;
import java.util.*;
import java.util.function.Predicate;
import java.util.stream.Collectors;

public class AnnotatedClass<T> {
    private final Class<T> clazz;

    private final Map<Class<? extends Annotation>, List<Annotation>> annotationsMap;
    private final List<Annotation> annotations;

    private final List<AnnotatedClass<?>> elementsClasses;

    public AnnotatedClass(Class<T> clazz) {
        this(clazz, null);
    }

    public AnnotatedClass(Class<T> clazz, Collection<Annotation> annotations) {
        this(clazz, annotations, null);
    }

    public AnnotatedClass(Class<T> clazz, Collection<Annotation> annotations, List<AnnotatedClass<?>> elementsClasses) {
        this.clazz = clazz;

        this.annotations = annotations == null ? Collections.emptyList() : new ArrayList<>(annotations);
        this.annotationsMap = this.annotations.stream().collect(Collectors.groupingBy(Annotation::annotationType));

        this.elementsClasses = elementsClasses == null ? Collections.emptyList() : new ArrayList<>(elementsClasses);
    }

    public Class<T> getType() {
        return clazz;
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

    public List<AnnotatedClass<?>> getElementsClasses() {
        return Collections.unmodifiableList(elementsClasses);
    }

    public int getElementsCount() {
        return elementsClasses.size();
    }

    public <E> AnnotatedClass<E> getElementsClass(int idx) {
        return (AnnotatedClass<E>) elementsClasses.get(idx);
    }
}
