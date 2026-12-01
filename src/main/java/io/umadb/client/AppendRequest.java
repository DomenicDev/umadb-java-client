package io.umadb.client;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

/**
 * Represents a request to append one or more events.
 *
 * @param events
 *        the non-null, non-empty list of events to append
 * @param condition
 *        an optional {@link AppendCondition} that must be satisfied
 *        for the append operation to succeed; may be {@code null}
 * @param trackingInfo
 *        optional checkpointing information advancing the source's tracking
 *        cursor when the append succeeds; may be {@code null}
 */
public record AppendRequest(
        List<Event> events,
        AppendCondition condition,
        TrackingInfo trackingInfo
) {

    /**
     * Creates a new {@code AppendRequest}.
     *
     * @throws IllegalArgumentException if {@code events} is {@code null} or empty
     */
    public AppendRequest {
        if (events == null || events.isEmpty()) {
            throw new IllegalArgumentException("events must not be null or empty");
        }
        // Defensive copy to preserve immutability
        events = List.copyOf(events);
    }

    /**
     * Creates an {@code AppendRequest} without tracking info.
     *
     * @param events    the events to append
     * @param condition the append condition to apply; may be {@code null}
     * @throws IllegalArgumentException if {@code events} is {@code null} or empty
     */
    public AppendRequest(List<Event> events, AppendCondition condition) {
        this(events, condition, null);
    }

    /**
     * Creates an {@code AppendRequest} without any append condition.
     *
     * @param events the events to append
     * @return a new {@code AppendRequest}
     * @throws IllegalArgumentException if {@code events} is {@code null} or empty
     */
    public static AppendRequest of(List<Event> events) {
        return new AppendRequest(events, null, null);
    }

    /**
     * Creates an {@code AppendRequest} with the given append condition.
     *
     * @param events    the events to append
     * @param condition the append condition to apply
     * @return a new {@code AppendRequest}
     * @throws IllegalArgumentException if {@code events} is {@code null} or empty
     */
    public static AppendRequest of(List<Event> events, AppendCondition condition) {
        return new AppendRequest(events, condition, null);
    }

    /**
     * Returns a copy of this request with the given append condition applied.
     *
     * @param condition the append condition to apply
     * @return a new {@code AppendRequest} with the specified condition
     */
    public AppendRequest withCondition(AppendCondition condition) {
        return new AppendRequest(this.events, condition, this.trackingInfo);
    }

    /**
     * Returns a copy of this request that also advances the given tracking cursor
     * when the append succeeds.
     *
     * @param trackingInfo the tracking info to checkpoint; may be {@code null}
     * @return a new {@code AppendRequest} with the specified tracking info
     */
    public AppendRequest withTrackingInfo(TrackingInfo trackingInfo) {
        return new AppendRequest(this.events, this.condition, trackingInfo);
    }

    /**
     * Returns a new builder for constructing an {@code AppendRequest} fluently.
     * <p>
     * Example:
     * <pre>{@code
     * AppendRequest request = AppendRequest.builder()
     *         .event(event)
     *         .condition(condition)
     *         .trackingInfo("order-projection", lastProcessedPosition)
     *         .build();
     * }</pre>
     *
     * @return a new, empty {@link Builder}
     */
    public static Builder builder() {
        return new Builder();
    }

    /**
     * A mutable builder for {@link AppendRequest}.
     * <p>
     * Events accumulate across calls; at least one event is required. Builders are
     * not thread-safe, but may be reused: modifying a builder after {@link #build()}
     * does not affect previously built requests.
     */
    public static final class Builder {

        private final List<Event> events = new ArrayList<>();
        private AppendCondition condition;
        private TrackingInfo trackingInfo;

        private Builder() {
        }

        /**
         * Adds a single event to append.
         *
         * @param event the event to add
         * @return this builder
         * @throws IllegalArgumentException if {@code event} is {@code null}
         */
        public Builder event(Event event) {
            BuilderSupport.add(this.events, event, "event");
            return this;
        }

        /**
         * Adds the given events to append, preserving their order.
         *
         * @param events the events to add
         * @return this builder
         * @throws IllegalArgumentException if {@code events} or any of its elements is {@code null}
         */
        public Builder events(Event... events) {
            BuilderSupport.addAll(this.events, events, "events");
            return this;
        }

        /**
         * Adds the given events to append, preserving their order.
         *
         * @param events the events to add
         * @return this builder
         * @throws IllegalArgumentException if {@code events} or any of its elements is {@code null}
         */
        public Builder events(Collection<Event> events) {
            BuilderSupport.addAll(this.events, events, "events");
            return this;
        }

        /**
         * Sets the condition that must hold for the append to succeed.
         *
         * @param condition the append condition; may be {@code null} for none
         * @return this builder
         */
        public Builder condition(AppendCondition condition) {
            this.condition = condition;
            return this;
        }

        /**
         * Sets the tracking info to checkpoint atomically with the append.
         *
         * @param trackingInfo the tracking info; may be {@code null} for none
         * @return this builder
         */
        public Builder trackingInfo(TrackingInfo trackingInfo) {
            this.trackingInfo = trackingInfo;
            return this;
        }

        /**
         * Sets the tracking info to checkpoint atomically with the append.
         * <p>
         * Shorthand for {@code trackingInfo(TrackingInfo.of(source, position))}.
         *
         * @param source   the consumer identifier
         * @param position the position processed up to
         * @return this builder
         * @throws IllegalArgumentException if {@code source} is blank or {@code position} is negative
         */
        public Builder trackingInfo(String source, long position) {
            this.trackingInfo = TrackingInfo.of(source, position);
            return this;
        }

        /**
         * Builds the {@link AppendRequest}.
         *
         * @return a new {@code AppendRequest}
         * @throws IllegalArgumentException if no events were added
         */
        public AppendRequest build() {
            return new AppendRequest(events, condition, trackingInfo);
        }
    }
}
