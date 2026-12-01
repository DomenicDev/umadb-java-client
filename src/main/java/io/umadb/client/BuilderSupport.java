package io.umadb.client;

import java.util.Arrays;
import java.util.Collection;
import java.util.List;

/**
 * Shared helpers for the nested record builders.
 * <p>
 * Builders only reject {@code null} values passed to their collection-adding
 * methods, because once added the record can no longer report which call was at
 * fault. All other validation is left to the record's canonical constructor.
 */
final class BuilderSupport {

    private BuilderSupport() {
    }

    static <T> void add(List<T> target, T element, String name) {
        if (element == null) {
            throw new IllegalArgumentException(name + " must not be null");
        }
        target.add(element);
    }

    static <T> void addAll(List<T> target, Collection<? extends T> elements, String name) {
        if (elements == null) {
            throw new IllegalArgumentException(name + " must not be null");
        }
        for (T element : elements) {
            add(target, element, name + " element");
        }
    }

    static <T> void addAll(List<T> target, T[] elements, String name) {
        if (elements == null) {
            throw new IllegalArgumentException(name + " must not be null");
        }
        addAll(target, Arrays.asList(elements), name);
    }
}
