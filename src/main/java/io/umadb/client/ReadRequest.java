package io.umadb.client;

/**
 * Represents a request to read events from the event store.
 * <p>
 * A {@code ReadRequest} can be sent to the Read RPC to retrieve events matching a {@link Query}.
 * Optional fields allow controlling the starting position, reading direction, maximum number of events,
 * and batch size.
 *
 * <p>
 * A read terminates at the head position captured when the request was received. To keep
 * receiving events as they are appended, use {@link SubscribeRequest} with
 * {@link UmaDbClient#subscribe(SubscribeRequest)} instead.
 *
 * <p>
 * Defaults:
 * <ul>
 *     <li>{@code backwards} defaults to {@code false}</li>
 *     <li>{@code start}, {@code limit}, and {@code batchSize} are optional</li>
 * </ul>
 *
 * @param query      optional filter for selecting specific event types or tags; may be {@code null} to read all events
 * @param start      optional sequence number to start reading from; must be >= 0 if provided
 * @param backwards  optional flag to read in reverse order; defaults to {@code false} if null
 * @param limit      optional maximum number of events to return; must be > 0 if provided
 * @param batchSize  optional batch size hint for streaming responses; must be > 0 if provided
 */
public record ReadRequest(
        Query query,
        Long start,
        Boolean backwards,
        Integer limit,
        Integer batchSize
) {

    public ReadRequest {
        if (start != null && start < 0) {
            throw new IllegalArgumentException("start must be >= 0");
        }
        if (limit != null && limit <= 0) {
            throw new IllegalArgumentException("limit must be > 0");
        }
        if (batchSize != null && batchSize <= 0) {
            throw new IllegalArgumentException("batchSize must be > 0");
        }
    }

    /**
     * Creates a minimal {@code ReadRequest} selecting all events from the beginning.
     *
     * @return a {@code ReadRequest} with default parameters
     */
    public static ReadRequest all() {
        return new ReadRequest(null, null, false, null, null);
    }

    /**
     * Creates a {@code ReadRequest} for a specific query.
     *
     * @param query the query to filter events; may be {@code null} to read all events
     * @return a {@code ReadRequest} with default parameters
     */
    public static ReadRequest of(Query query) {
        return new ReadRequest(query, null, false, null, null);
    }

    /**
     * Returns a copy of this request with a specified start position.
     *
     * @param start sequence number to start reading from
     * @return a new {@code ReadRequest} with the specified start
     */
    public ReadRequest withStart(long start) {
        return new ReadRequest(query, start, backwards, limit, batchSize);
    }

    /**
     * Returns a copy of this request with a specified read direction.
     *
     * @param backwards true to read in reverse order
     * @return a new {@code ReadRequest} with the specified direction
     */
    public ReadRequest withDirection(boolean backwards) {
        return new ReadRequest(query, start, backwards, limit, batchSize);
    }

    /**
     * Returns a copy of this request with a specified limit.
     *
     * @param limit maximum number of events to return
     * @return a new {@code ReadRequest} with the specified limit
     */
    public ReadRequest withLimit(int limit) {
        return new ReadRequest(query, start, backwards, limit, batchSize);
    }

    /**
     * Returns a copy of this request with a specified batch size hint.
     *
     * @param batchSize maximum number of events per response chunk
     * @return a new {@code ReadRequest} with the specified batch size
     */
    public ReadRequest withBatchSize(int batchSize) {
        return new ReadRequest(query, start, backwards, limit, batchSize);
    }

    /**
     * Returns a new builder for constructing a {@code ReadRequest} fluently.
     * <p>
     * Example:
     * <pre>{@code
     * ReadRequest request = ReadRequest.builder()
     *         .query(query)
     *         .start(0)
     *         .backwards()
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
     * All settings are optional; the read direction defaults to forwards. Validation
     * is performed by {@link #build()}, which applies the same rules as the
     * {@link ReadRequest} constructor. Builders are not thread-safe.
     */
    public static final class Builder {

        private Query query;
        private Long start;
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
         * Sets the sequence position to start reading from.
         *
         * @param start the start position; must be &gt;= 0
         * @return this builder
         */
        public Builder start(long start) {
            this.start = start;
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
            return new ReadRequest(query, start, backwards, limit, batchSize);
        }
    }
}
