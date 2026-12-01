package io.umadb.client;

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
    void constructor_shouldCreateRequest_whenArgumentsAreValid() {
        List<Event> events = List.of(EVENT);

        AppendRequest request = new AppendRequest(events, CONDITION);

        assertEquals(events, request.events());
        assertEquals(CONDITION, request.condition());
    }

    @Test
    void constructor_shouldAllowNullCondition() {
        List<Event> events = List.of(EVENT);

        AppendRequest request = new AppendRequest(events, null);

        assertEquals(events, request.events());
        assertNull(request.condition());
    }

    @Test
    void constructor_shouldThrowException_whenEventsIsNull() {
        IllegalArgumentException exception =
                assertThrows(IllegalArgumentException.class,
                        () -> new AppendRequest(null, null));

        assertEquals("events must not be null or empty", exception.getMessage());
    }

    @Test
    void constructor_shouldThrowException_whenEventsIsEmpty() {
        IllegalArgumentException exception =
                assertThrows(IllegalArgumentException.class,
                        () -> new AppendRequest(List.of(), null));

        assertEquals("events must not be null or empty", exception.getMessage());
    }

    @Test
    void eventsList_shouldBeUnmodifiable() {
        List<Event> mutableEvents = List.of(EVENT);
        AppendRequest request = new AppendRequest(mutableEvents, null);

        assertThrows(UnsupportedOperationException.class,
                () -> request.events().add(EVENT));
    }

    @Test
    void of_shouldCreateRequestWithoutCondition() {
        List<Event> events = List.of(EVENT);

        AppendRequest request = AppendRequest.of(events);

        assertEquals(events, request.events());
        assertNull(request.condition());
    }

    @Test
    void of_shouldCreateRequestWithCondition() {
        List<Event> events = List.of(EVENT);

        AppendRequest request = AppendRequest.of(events, CONDITION);

        assertEquals(events, request.events());
        assertEquals(CONDITION, request.condition());
    }

    @Test
    void withCondition_shouldReturnNewInstanceWithCondition() {
        List<Event> events = List.of(EVENT);
        AppendRequest original = AppendRequest.of(events);

        AppendRequest updated = original.withCondition(CONDITION);

        assertNotSame(original, updated);
        assertEquals(events, updated.events());
        assertEquals(CONDITION, updated.condition());
        assertNull(original.condition());
    }

    @Nested
    class BuilderTest {

        private static final Event FIRST = Event.of("first", "tag", "1".getBytes(UTF_8));
        private static final Event SECOND = Event.of("second", "tag", "2".getBytes(UTF_8));
        private static final Event THIRD = Event.of("third", "tag", "3".getBytes(UTF_8));
        private static final AppendCondition CONDITION_FOR_BUILDER =
                AppendCondition.failIfExists(Query.of(QueryItem.ofTags(List.of("tag"))));

        @Test
        void build_shouldEqualRequestCreatedViaConstructor() {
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
        void build_shouldDefaultToNoConditionAndNoTrackingInfo() {
            AppendRequest built = AppendRequest.builder().event(FIRST).build();

            assertEquals(AppendRequest.of(List.of(FIRST)), built);
            assertNull(built.condition());
            assertNull(built.trackingInfo());
        }

        @Test
        void events_shouldAccumulateInOrder() {
            AppendRequest built = AppendRequest.builder()
                    .event(FIRST)
                    .events(SECOND)
                    .events(List.of(THIRD))
                    .build();

            assertEquals(List.of(FIRST, SECOND, THIRD), built.events());
        }

        @Test
        void trackingInfoShorthand_shouldEqualTrackingInfoOf() {
            AppendRequest built = AppendRequest.builder()
                    .event(FIRST)
                    .trackingInfo("projection", 7L)
                    .build();

            assertEquals(TrackingInfo.of("projection", 7L), built.trackingInfo());
        }

        @Test
        void build_withoutEvents_shouldThrow() {
            var ex = assertThrows(IllegalArgumentException.class,
                    () -> AppendRequest.builder().condition(CONDITION_FOR_BUILDER).build());
            assertEquals("events must not be null or empty", ex.getMessage());
        }

        @Test
        void addingNullValues_shouldThrow() {
            AppendRequest.Builder builder = AppendRequest.builder();

            assertThrows(IllegalArgumentException.class, () -> builder.event(null));
            assertThrows(IllegalArgumentException.class, () -> builder.events((Event[]) null));
            assertThrows(IllegalArgumentException.class, () -> builder.events((List<Event>) null));
            assertThrows(IllegalArgumentException.class, () -> builder.events(FIRST, null));
        }

        @Test
        void modifyingBuilderAfterBuild_shouldNotAffectBuiltRequest() {
            AppendRequest.Builder builder = AppendRequest.builder().event(FIRST);
            AppendRequest request = builder.build();

            builder.event(SECOND).condition(CONDITION_FOR_BUILDER);

            assertEquals(List.of(FIRST), request.events());
            assertNull(request.condition());
        }
    }
}
