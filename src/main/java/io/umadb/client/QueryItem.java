package io.umadb.client;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

/**
 * Defines a single criterion for matching events.
 * <p>
 * A {@code QueryItem} matches an event if:
 * <ul>
 *   <li>at least one of its {@code types} matches the event type,
 *       or {@code types} is empty; <strong>and</strong></li>
 *   <li>all of its {@code tags} match one of the event tags,
 *       or {@code tags} is empty.</li>
 * </ul>
 *
 * <p>
 * Semantics:
 * <ul>
 *   <li>{@code types} represents a logical OR across event types</li>
 *   <li>{@code tags} represents a logical AND across event tags</li>
 * </ul>
 *
 * <p>
 * {@code QueryItem}s are combined in a {@link Query} to define
 * which events should be selected.
 *
 * @param types
 *        a non-null list of event types; may be empty
 * @param tags
 *        a non-null list of tags; may be empty
 */
public record QueryItem(
        List<String> types,
        List<String> tags
) {

    /**
     * Creates a new {@code QueryItem}.
     *
     * @throws IllegalArgumentException if {@code types} or {@code tags} is {@code null}
     */
    public QueryItem {
        if (types == null) {
            throw new IllegalArgumentException("types must not be null");
        }
        if (tags == null) {
            throw new IllegalArgumentException("tags must not be null");
        }

        types = List.copyOf(types);
        tags = List.copyOf(tags);
    }

    /**
     * Creates a {@code QueryItem} that matches all events.
     *
     * @return a {@code QueryItem} with no type or tag constraints
     */
    public static QueryItem matchAll() {
        return new QueryItem(List.of(), List.of());
    }

    /**
     * Creates a {@code QueryItem} that matches events of the given types.
     *
     * @param types the event types to match (logical OR)
     * @return a {@code QueryItem} with the given type constraints
     * @throws IllegalArgumentException if {@code types} is {@code null}
     */
    public static QueryItem ofTypes(List<String> types) {
        return new QueryItem(types, List.of());
    }

    /**
     * Creates a {@code QueryItem} that matches events containing all the given tags.
     *
     * @param tags the tags to match (logical AND)
     * @return a {@code QueryItem} with the given tag constraints
     * @throws IllegalArgumentException if {@code tags} is {@code null}
     */
    public static QueryItem ofTags(List<String> tags) {
        return new QueryItem(List.of(), tags);
    }

    /**
     * Creates a {@code QueryItem} that matches events that have any of the given types
     * and containing all the given tags.
     *
     * @param types the event types to match (logical OR)
     * @param tags  the tags to match (logical AND)
     * @return a {@code QueryItem} with both type and tag constraints
     * @throws IllegalArgumentException if {@code types} or {@code tags} is {@code null}
     */
    public static QueryItem of(List<String> types, List<String> tags) {
        return new QueryItem(types, tags);
    }

    /**
     * Returns a new builder for constructing a {@code QueryItem} fluently.
     * <p>
     * Example:
     * <pre>{@code
     * QueryItem item = QueryItem.builder()
     *         .types("order-created", "order-updated")
     *         .tag("order-123")
     *         .build();
     * }</pre>
     * A builder with no types and no tags produces an item matching all events.
     *
     * @return a new, empty {@link Builder}
     */
    public static Builder builder() {
        return new Builder();
    }

    /**
     * A mutable builder for {@link QueryItem}.
     * <p>
     * Types and tags accumulate across calls. Builders are not thread-safe, but may
     * be reused: modifying a builder after {@link #build()} does not affect
     * previously built items.
     */
    public static final class Builder {

        private final List<String> types = new ArrayList<>();
        private final List<String> tags = new ArrayList<>();

        private Builder() {
        }

        /**
         * Adds a single event type to match (logical OR across types).
         *
         * @param type the event type to add
         * @return this builder
         * @throws IllegalArgumentException if {@code type} is {@code null}
         */
        public Builder type(String type) {
            BuilderSupport.add(this.types, type, "type");
            return this;
        }

        /**
         * Adds the given event types to match (logical OR across types).
         *
         * @param types the event types to add
         * @return this builder
         * @throws IllegalArgumentException if {@code types} or any of its elements is {@code null}
         */
        public Builder types(String... types) {
            BuilderSupport.addAll(this.types, types, "types");
            return this;
        }

        /**
         * Adds the given event types to match (logical OR across types).
         *
         * @param types the event types to add
         * @return this builder
         * @throws IllegalArgumentException if {@code types} or any of its elements is {@code null}
         */
        public Builder types(Collection<String> types) {
            BuilderSupport.addAll(this.types, types, "types");
            return this;
        }

        /**
         * Adds a single tag that matching events must carry (logical AND across tags).
         *
         * @param tag the tag to add
         * @return this builder
         * @throws IllegalArgumentException if {@code tag} is {@code null}
         */
        public Builder tag(String tag) {
            BuilderSupport.add(this.tags, tag, "tag");
            return this;
        }

        /**
         * Adds tags that matching events must carry (logical AND across tags).
         *
         * @param tags the tags to add
         * @return this builder
         * @throws IllegalArgumentException if {@code tags} or any of its elements is {@code null}
         */
        public Builder tags(String... tags) {
            BuilderSupport.addAll(this.tags, tags, "tags");
            return this;
        }

        /**
         * Adds tags that matching events must carry (logical AND across tags).
         *
         * @param tags the tags to add
         * @return this builder
         * @throws IllegalArgumentException if {@code tags} or any of its elements is {@code null}
         */
        public Builder tags(Collection<String> tags) {
            BuilderSupport.addAll(this.tags, tags, "tags");
            return this;
        }

        /**
         * Builds the {@link QueryItem}.
         *
         * @return a new {@code QueryItem}
         */
        public QueryItem build() {
            return new QueryItem(types, tags);
        }
    }
}