package io.umadb.client;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.function.Consumer;

/**
 * Represents a query composed of zero or more {@link QueryItem}s.
 * <p>
 * A {@code Query} is used to describe conditions for selecting or
 * matching events. An empty query matches all events.
 *
 * @param items
 *        a non-null list of query items; may be empty
 */
public record Query(List<QueryItem> items) {

    /**
     * Creates a new {@code Query}.
     *
     * @throws IllegalArgumentException if {@code items} is {@code null}
     */
    public Query {
        if (items == null) {
            throw new IllegalArgumentException("items must not be null");
        }
        // Defensive copy to preserve immutability
        items = List.copyOf(items);
    }

    /**
     * Creates an empty {@code Query} that matches all events.
     *
     * @return an empty {@code Query}
     */
    public static Query empty() {
        return new Query(List.of());
    }

    /**
     * Creates a {@code Query} containing a single query item.
     *
     * @param item the query item
     * @return a {@code Query} containing the given item
     * @throws IllegalArgumentException if {@code item} is {@code null}
     */
    public static Query of(QueryItem item) {
        if (item == null) {
            throw new IllegalArgumentException("item must not be null");
        }
        return new Query(List.of(item));
    }

    /**
     * Creates a {@code Query} containing the given query items.
     *
     * @param items the query items
     * @return a {@code Query} containing the given items
     * @throws IllegalArgumentException if {@code items} is {@code null}
     */
    public static Query of(List<QueryItem> items) {
        return new Query(items);
    }

    /**
     * Returns a new {@code Query} with the given item appended.
     *
     * @param item the query item to add
     * @return a new {@code Query} including the given item
     * @throws IllegalArgumentException if {@code item} is {@code null}
     */
    public Query and(QueryItem item) {
        if (item == null) {
            throw new IllegalArgumentException("item must not be null");
        }
        return new Query(
                new java.util.ArrayList<>() {{
                    addAll(items);
                    add(item);
                }}
        );
    }

    /**
     * Returns a new builder for constructing a {@code Query} fluently.
     * <p>
     * Example:
     * <pre>{@code
     * Query query = Query.builder()
     *         .item(i -> i.type("order-created").tag("order-123"))
     *         .item(i -> i.type("order-cancelled").tag("order-123"))
     *         .build();
     * }</pre>
     * A builder with no items produces an empty query matching all events.
     *
     * @return a new, empty {@link Builder}
     */
    public static Builder builder() {
        return new Builder();
    }

    /**
     * A mutable builder for {@link Query}.
     * <p>
     * Items accumulate across calls. Builders are not thread-safe, but may be
     * reused: modifying a builder after {@link #build()} does not affect
     * previously built queries.
     */
    public static final class Builder {

        private final List<QueryItem> items = new ArrayList<>();

        private Builder() {
        }

        /**
         * Adds a single query item.
         *
         * @param item the query item to add
         * @return this builder
         * @throws IllegalArgumentException if {@code item} is {@code null}
         */
        public Builder item(QueryItem item) {
            BuilderSupport.add(this.items, item, "item");
            return this;
        }

        /**
         * Adds a query item configured through a {@link QueryItem.Builder}.
         * <p>
         * Example: {@code .item(i -> i.type("order-created").tag("order-123"))}
         *
         * @param configurer configures a fresh {@code QueryItem.Builder}
         * @return this builder
         * @throws IllegalArgumentException if {@code configurer} is {@code null}
         */
        public Builder item(Consumer<QueryItem.Builder> configurer) {
            if (configurer == null) {
                throw new IllegalArgumentException("configurer must not be null");
            }
            QueryItem.Builder itemBuilder = QueryItem.builder();
            configurer.accept(itemBuilder);
            this.items.add(itemBuilder.build());
            return this;
        }

        /**
         * Adds the given query items.
         *
         * @param items the query items to add
         * @return this builder
         * @throws IllegalArgumentException if {@code items} or any of its elements is {@code null}
         */
        public Builder items(QueryItem... items) {
            BuilderSupport.addAll(this.items, items, "items");
            return this;
        }

        /**
         * Adds the given query items.
         *
         * @param items the query items to add
         * @return this builder
         * @throws IllegalArgumentException if {@code items} or any of its elements is {@code null}
         */
        public Builder items(Collection<QueryItem> items) {
            BuilderSupport.addAll(this.items, items, "items");
            return this;
        }

        /**
         * Builds the {@link Query}.
         *
         * @return a new {@code Query}
         */
        public Query build() {
            return new Query(items);
        }
    }
}
