package io.umadb.client;

/**
 * Represents a request to read events from the event store.
 * <p>
 * A {@code ReadRequest} can be sent to the Read RPC to retrieve events matching a {@link Query}.
 * Optional fields allow controlling the position to read from, reading direction, maximum number of
 * events, and batch size.
 *
 * <p>
 * A read terminates at the head position captured when the request was received. To keep
 * receiving events as they are appended, use {@link SubscribeRequest} with
 * {@link UmaDbClient#subscribe(SubscribeRequest)} instead.
 *
 * <p>
 * The read position is given by {@code after}, which is <em>exclusive</em> in the direction of
 * the read: a forwards read returns events with positions greater than {@code after}, a
 * backwards read events with positions less than {@code after}. The older, inclusive
 * {@code start} is deprecated; {@code start} and {@code after} must not both be set.
 * Reads using {@code after} require UmaDB 0.8.1 or newer: older servers ignore the field and
 * read from the beginning.
 *
 * <p>
 * Defaults:
 * <ul>
 *     <li>{@code backwards} defaults to {@code false}</li>
 *     <li>{@code after}, {@code limit}, and {@code batchSize} are optional</li>
 * </ul>
 *
 * @param query      optional filter for selecting specific event types or tags; may be {@code null} to read all events
 * @param start      optional sequence number to start reading from (inclusive); must be >= 0 if provided.
 *                   Deprecated in favour of {@code after}
 * @param backwards  optional flag to read in reverse order; defaults to {@code false} if null
 * @param limit      optional maximum number of events to return; must be > 0 if provided
 * @param batchSize  optional batch size hint for streaming responses; must be > 0 if provided
 * @param after      optional sequence number to read from (exclusive); must be >= 0 if provided
 */
public record ReadRequest(
        Query query,
        @Deprecated(since = "0.8") Long start,
        Boolean backwards,
        Integer limit,
        Integer batchSize,
        Long after
) {

    /**
     * Creates a new {@code ReadRequest}.
     *
     * @throws IllegalArgumentException if validation constraints are violated, or if both
     *                                  {@code start} and {@code after} are set
     */
    public ReadRequest {
        if (start != null && start < 0) {
            throw new IllegalArgumentException("start must be >= 0");
        }
        if (after != null && after < 0) {
            throw new IllegalArgumentException("after must be >= 0");
        }
        if (start != null && after != null) {
            throw new IllegalArgumentException("start and after must not both be set");
        }
        if (limit != null && limit <= 0) {
            throw new IllegalArgumentException("limit must be > 0");
        }
        if (batchSize != null && batchSize <= 0) {
            throw new IllegalArgumentException("batchSize must be > 0");
        }
    }

    /**
     * Creates a new {@code ReadRequest} positioned by the deprecated, inclusive {@code start}.
     * <p>
     * Retained so that code written against earlier versions keeps compiling. Prefer
     * {@link #builder()} with {@link Builder#after(long)}.
     *
     * @param query     optional query; may be {@code null} to read all events
     * @param start     optional sequence number to start reading from (inclusive)
     * @param backwards optional flag to read in reverse order
     * @param limit     optional maximum number of events to return
     * @param batchSize optional batch size hint
     * @throws IllegalArgumentException if validation constraints are violated
     */
    public ReadRequest(Query query, Long start, Boolean backwards, Integer limit, Integer batchSize) {
        this(query, start, backwards, limit, batchSize, null);
    }

    /**
     * Creates a minimal {@code ReadRequest} selecting all events from the beginning.
     *
     * @return a {@code ReadRequest} with default parameters
     */
    public static ReadRequest all() {
        return new ReadRequest(null, null, false, null, null, null);
    }

    /**
     * Creates a {@code ReadRequest} for a specific query.
     *
     * @param query the query to filter events; may be {@code null} to read all events
     * @return a {@code ReadRequest} with default parameters
     */
    public static ReadRequest of(Query query) {
        return new ReadRequest(query, null, false, null, null, null);
    }

    /**
     * Returns a copy of this request with a specified, inclusive start position.
     * <p>
     * Any {@code after} position is cleared, since the two cannot be combined.
     *
     * @param start sequence number to start reading from (inclusive)
     * @return a new {@code ReadRequest} with the specified start
     * @deprecated use {@link #withAfter(long)}, which is exclusive: {@code withStart(n)} on a
     *             forwards read is equivalent to {@code withAfter(n - 1)} for {@code n >= 1}
     */
    @Deprecated(since = "0.8")
    public ReadRequest withStart(long start) {
        return new ReadRequest(query, start, backwards, limit, batchSize, null);
    }

    /**
     * Returns a copy of this request reading from the given position, exclusive in the
     * direction of the read.
     * <p>
     * Any deprecated {@code start} position is cleared, since the two cannot be combined.
     * Requires UmaDB 0.8.1 or newer.
     *
     * @param after sequence number to read from (exclusive)
     * @return a new {@code ReadRequest} with the specified position
     */
    public ReadRequest withAfter(long after) {
        return new ReadRequest(query, null, backwards, limit, batchSize, after);
    }

    /**
     * Returns a copy of this request with a specified read direction.
     *
     * @param backwards true to read in reverse order
     * @return a new {@code ReadRequest} with the specified direction
     */
    public ReadRequest withDirection(boolean backwards) {
        return new ReadRequest(query, start, backwards, limit, batchSize, after);
    }

    /**
     * Returns a copy of this request with a specified limit.
     *
     * @param limit maximum number of events to return
     * @return a new {@code ReadRequest} with the specified limit
     */
    public ReadRequest withLimit(int limit) {
        return new ReadRequest(query, start, backwards, limit, batchSize, after);
    }

    /**
     * Returns a copy of this request with a specified batch size hint.
     *
     * @param batchSize maximum number of events per response chunk
     * @return a new {@code ReadRequest} with the specified batch size
     */
    public ReadRequest withBatchSize(int batchSize) {
        return new ReadRequest(query, start, backwards, limit, batchSize, after);
    }

    /**
     * Returns a new builder for constructing a {@code ReadRequest} fluently.
     * <p>
     * Example:
     * <pre>{@code
     * ReadRequest request = ReadRequest.builder()
     *         .query(query)
     *         .after(lastSeenPosition)
     *         .limit(10)
     *         .build();
     * }</pre>
     * An unconfigured builder is equivalent to {@link #all()}.
     *
     * @return a new {@link Builder} with default settings
     */
    public static Builder builder() {
        return new Builder();
    }

    /**
     * A mutable builder for {@link ReadRequest}.
     * <p>
     * All settings are optional; the read direction defaults to forwards. Since
     * {@code after} and the deprecated {@code start} cannot be combined, setting one clears
     * the other. Validation is performed by {@link #build()}, which applies the same rules
     * as the {@link ReadRequest} constructor. Builders are not thread-safe.
     */
    public static final class Builder {

        private Query query;
        private Long start;
        private Long after;
        private boolean backwards;
        private Integer limit;
        private Integer batchSize;

        private Builder() {
        }

        /**
         * Sets the query selecting which events to read.
         *
         * @param query the query; may be {@code null} to read all events
         * @return this builder
         */
        public Builder query(Query query) {
            this.query = query;
            return this;
        }

        /**
         * Reads from the given position, exclusive in the direction of the read: a forwards
         * read returns events after it, a backwards read events before it.
         * <p>
         * Clears any {@link #start(long)} set earlier. Requires UmaDB 0.8.1 or newer.
         *
         * @param after the position to read from (exclusive); must be &gt;= 0
         * @return this builder
         */
        public Builder after(long after) {
            this.after = after;
            this.start = null;
            return this;
        }

        /**
         * Sets the sequence position to start reading from (inclusive).
         * <p>
         * Clears any {@link #after(long)} set earlier.
         *
         * @param start the start position; must be &gt;= 0
         * @return this builder
         * @deprecated use {@link #after(long)}, which is exclusive: {@code start(n)} on a
         *             forwards read is equivalent to {@code after(n - 1)} for {@code n >= 1}
         */
        @Deprecated(since = "0.8")
        public Builder start(long start) {
            this.start = start;
            this.after = null;
            return this;
        }

        /**
         * Reads events in ascending order (the default).
         *
         * @return this builder
         */
        public Builder forwards() {
            this.backwards = false;
            return this;
        }

        /**
         * Reads events in descending order.
         *
         * @return this builder
         */
        public Builder backwards() {
            this.backwards = true;
            return this;
        }

        /**
         * Sets the read direction.
         *
         * @param backwards {@code true} to read in descending order
         * @return this builder
         */
        public Builder backwards(boolean backwards) {
            this.backwards = backwards;
            return this;
        }

        /**
         * Sets the maximum number of events to return.
         *
         * @param limit the limit; must be &gt; 0
         * @return this builder
         */
        public Builder limit(int limit) {
            this.limit = limit;
            return this;
        }

        /**
         * Sets the batch size hint for streamed responses.
         *
         * @param batchSize the maximum number of events per response; must be &gt; 0
         * @return this builder
         */
        public Builder batchSize(int batchSize) {
            this.batchSize = batchSize;
            return this;
        }

        /**
         * Builds the {@link ReadRequest}.
         *
         * @return a new {@code ReadRequest}
         * @throws IllegalArgumentException if validation constraints are violated
         */
        public ReadRequest build() {
            return new ReadRequest(query, start, backwards, limit, batchSize, after);
        }
    }
}
