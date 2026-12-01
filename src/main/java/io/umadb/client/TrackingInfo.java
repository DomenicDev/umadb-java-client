package io.umadb.client;

/**
 * Represents the read/processing progress of a named consumer or projection.
 * <p>
 * Tracking info lets a consumer checkpoint how far it has processed the event
 * stream. It can be attached to an {@link AppendRequest} to advance the cursor
 * atomically with the append, and read back later via
 * {@link UmaDbClient#getTrackingInfo(String)}.
 *
 * @param source   the unique identifier of the consumer, projection, or system
 *                 tracking the events
 * @param position the sequence position up to which the source has successfully
 *                 processed
 */
public record TrackingInfo(
        String source,
        long position
) {

    /**
     * Creates a new {@code TrackingInfo}.
     *
     * @throws IllegalArgumentException if validation constraints are violated
     */
    public TrackingInfo {
        if (source == null || source.isBlank()) {
            throw new IllegalArgumentException("source must not be null or blank");
        }
        if (position < 0) {
            throw new IllegalArgumentException("position must be >= 0");
        }
    }

    /**
     * Creates a new {@code TrackingInfo}.
     *
     * @param source   the consumer identifier
     * @param position the position processed up to
     * @return a new {@code TrackingInfo}
     */
    public static TrackingInfo of(String source, long position) {
        return new TrackingInfo(source, position);
    }

    /**
     * Returns a copy of this tracking info advanced to the given position.
     *
     * @param position the new position
     * @return a new {@code TrackingInfo} for the same source
     */
    public TrackingInfo at(long position) {
        return new TrackingInfo(this.source, position);
    }

    /**
     * Returns a new builder for constructing a {@code TrackingInfo} fluently.
     * <p>
     * Example:
     * <pre>{@code
     * TrackingInfo tracking = TrackingInfo.builder()
     *         .source("order-projection")
     *         .position(lastProcessedPosition)
     *         .build();
     * }</pre>
     *
     * @return a new, empty {@link Builder}
     */
    public static Builder builder() {
        return new Builder();
    }

    /**
     * A mutable builder for {@link TrackingInfo}.
     * <p>
     * Both {@code source} and {@code position} are required. Builders are not thread-safe.
     */
    public static final class Builder {

        private String source;
        private Long position;

        private Builder() {
        }

        /**
         * Sets the identifier of the consumer or projection being tracked. Required.
         *
         * @param source the consumer identifier
         * @return this builder
         */
        public Builder source(String source) {
            this.source = source;
            return this;
        }

        /**
         * Sets the position up to which the source has processed. Required.
         *
         * @param position the processed position
         * @return this builder
         */
        public Builder position(long position) {
            this.position = position;
            return this;
        }

        /**
         * Builds the {@link TrackingInfo}.
         *
         * @return a new {@code TrackingInfo}
         * @throws IllegalArgumentException if {@code position} was never set, or if
         *                                  validation constraints are violated
         */
        public TrackingInfo build() {
            if (position == null) {
                throw new IllegalArgumentException("position must be set");
            }
            return new TrackingInfo(source, position);
        }
    }
}
