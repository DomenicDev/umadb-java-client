package io.umadb.client;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.UUID;

import static java.nio.charset.StandardCharsets.UTF_8;
import static org.junit.jupiter.api.Assertions.*;

class AppendRequestTest {

    // Simple stubs
    private static final Event EVENT = new Event(
            "type",
            List.of("tag1"),
            "TestData".getBytes(UTF_8),
            UUID.randomUUID()
    );

    private static final AppendCondition CONDITION =
            AppendCondition.failIfExists(new Query(List.of(new QueryItem(List.of("type1"), List.of("tag1")))));

    @Test
    @DisplayName("Constructor should create request when arguments are valid")
    void constructorShouldCreateRequestWhenArgumentsAreValid() {
        List<Event> events = List.of(EVENT);

        AppendRequest request = new AppendRequest(events, CONDITION);

        assertEquals(events, request.events());
        assertEquals(CONDITION, request.condition());
    }

    @Test
    @DisplayName("Constructor should allow null condition")
    void constructorShouldAllowNullCondition() {
        List<Event> events = List.of(EVENT);

        AppendRequest request = new AppendRequest(events, null);

        assertEquals(events, request.events());
        assertNull(request.condition());
    }

    @Test
    @DisplayName("Constructor should throw exception when events is null")
    void constructorShouldThrowExceptionWhenEventsIsNull() {
        IllegalArgumentException exception =
                assertThrows(IllegalArgumentException.class,
                        () -> new AppendRequest(null, null));

        assertEquals("events must not be null or empty", exception.getMessage());
    }

    @Test
    @DisplayName("Constructor should throw exception when events is empty")
    void constructorShouldThrowExceptionWhenEventsIsEmpty() {
        IllegalArgumentException exception =
                assertThrows(IllegalArgumentException.class,
                        () -> new AppendRequest(List.of(), null));

        assertEquals("events must not be null or empty", exception.getMessage());
    }

    @Test
    @DisplayName("The events list should be unmodifiable")
    void eventsListShouldBeUnmodifiable() {
        List<Event> mutableEvents = List.of(EVENT);
        List<Event> events = new AppendRequest(mutableEvents, null).events();

        assertThrows(UnsupportedOperationException.class,
                () -> events.add(EVENT));
    }

    @Test
    @DisplayName("of() should create request without condition")
    void ofShouldCreateRequestWithoutCondition() {
        List<Event> events = List.of(EVENT);

        AppendRequest request = AppendRequest.of(events);

        assertEquals(events, request.events());
        assertNull(request.condition());
    }

    @Test
    @DisplayName("of() should create request with condition")
    void ofShouldCreateRequestWithCondition() {
        List<Event> events = List.of(EVENT);

        AppendRequest request = AppendRequest.of(events, CONDITION);

        assertEquals(events, request.events());
        assertEquals(CONDITION, request.condition());
    }

    @Test
    @DisplayName("withCondition() should return new instance with condition")
    void withConditionShouldReturnNewInstanceWithCondition() {
        List<Event> events = List.of(EVENT);
        AppendRequest original = AppendRequest.of(events);

        AppendRequest updated = original.withCondition(CONDITION);

        assertNotSame(original, updated);
        assertEquals(events, updated.events());
        assertEquals(CONDITION, updated.condition());
        assertNull(original.condition());
    }

    @Nested
    @DisplayName("Builder")
    class BuilderTest {

        private static final Event FIRST = Event.of("first", "tag", "1".getBytes(UTF_8));
        private static final Event SECOND = Event.of("second", "tag", "2".getBytes(UTF_8));
        private static final Event THIRD = Event.of("third", "tag", "3".getBytes(UTF_8));
        private static final AppendCondition CONDITION_FOR_BUILDER =
                AppendCondition.failIfExists(Query.of(QueryItem.ofTags(List.of("tag"))));

        @Test
        @DisplayName("build() should equal request created via constructor")
        void buildShouldEqualRequestCreatedViaConstructor() {
            AppendRequest built = AppendRequest.builder()
                    .event(FIRST)
                    .condition(CONDITION_FOR_BUILDER)
                    .trackingInfo(TrackingInfo.of("projection", 7L))
                    .build();

            AppendRequest expected = new AppendRequest(
                    List.of(FIRST), CONDITION_FOR_BUILDER, TrackingInfo.of("projection", 7L));

            assertEquals(expected, built);
        }

        @Test
        @DisplayName("build() should default to no condition and no TrackingInfo")
        void buildShouldDefaultToNoConditionAndNoTrackingInfo() {
            AppendRequest built = AppendRequest.builder().event(FIRST).build();

            assertEquals(AppendRequest.of(List.of(FIRST)), built);
            assertNull(built.condition());
            assertNull(built.trackingInfo());
        }

        @Test
        @DisplayName("events() should accumulate in order")
        void eventsShouldAccumulateInOrder() {
            AppendRequest built = AppendRequest.builder()
                    .event(FIRST)
                    .events(SECOND)
                    .events(List.of(THIRD))
                    .build();

            assertEquals(List.of(FIRST, SECOND, THIRD), built.events());
        }

        @Test
        @DisplayName("trackingInfo(source, position) should equal TrackingInfo.of()")
        void trackingInfoShorthandShouldEqualTrackingInfoOf() {
            AppendRequest built = AppendRequest.builder()
                    .event(FIRST)
                    .trackingInfo("projection", 7L)
                    .build();

            assertEquals(TrackingInfo.of("projection", 7L), built.trackingInfo());
        }

        @Test
        @DisplayName("build() without events should throw")
        void buildWithoutEventsShouldThrow() {
            AppendRequest.Builder withoutEvents = AppendRequest.builder().condition(CONDITION_FOR_BUILDER);
            var ex = assertThrows(IllegalArgumentException.class, withoutEvents::build);
            assertEquals("events must not be null or empty", ex.getMessage());
        }

        @Test
        @DisplayName("Adding null values should throw")
        void addingNullValuesShouldThrow() {
            AppendRequest.Builder builder = AppendRequest.builder();

            assertThrows(IllegalArgumentException.class, () -> builder.event(null));
            assertThrows(IllegalArgumentException.class, () -> builder.events((Event[]) null));
            assertThrows(IllegalArgumentException.class, () -> builder.events((List<Event>) null));
            assertThrows(IllegalArgumentException.class, () -> builder.events(FIRST, null));
        }

        @Test
        @DisplayName("Modifying the builder after build() should not affect built request")
        void modifyingBuilderAfterBuildShouldNotAffectBuiltRequest() {
            AppendRequest.Builder builder = AppendRequest.builder().event(FIRST);
            AppendRequest request = builder.build();

            builder.event(SECOND).condition(CONDITION_FOR_BUILDER);

            assertEquals(List.of(FIRST), request.events());
            assertNull(request.condition());
        }
    }
}
