package io.umadb.client;

import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import java.nio.charset.StandardCharsets;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

class EventTest {

    private static final String TYPE = "user.created";
    private static final String TAG = "user";
    private static final byte[] DATA = new byte[]{1, 2, 3};

    @Test
    void constructor_shouldCreateEvent_whenAllFieldsAreValid() {
        UUID id = UUID.randomUUID();
        List<String> tags = List.of("a", "b");

        Event event = new Event(TYPE, tags, DATA, id);

        assertEquals(TYPE, event.type());
        assertEquals(tags, event.tags());
        assertArrayEquals(DATA, event.data());
        assertEquals(id, event.id());
        assertEquals(Map.of(), event.metadata());
    }

    @Test
    void constructor_shouldTreatNullMetadataAsEmpty() {
        Event event = new Event(TYPE, List.of(TAG), DATA, UUID.randomUUID(), null);

        assertEquals(Map.of(), event.metadata());
    }

    @Test
    void constructor_shouldDefensivelyCopyMetadata() {
        var mutableMetadata = new LinkedHashMap<String, String>();
        mutableMetadata.put("k", "v");

        Event event = new Event(TYPE, List.of(TAG), DATA, UUID.randomUUID(), mutableMetadata);
        mutableMetadata.put("added-later", "should-not-appear");

        assertEquals(Map.of("k", "v"), event.metadata());
        assertThrows(UnsupportedOperationException.class,
                () -> event.metadata().put("x", "y"));
    }

    @Test
    void withMetadata_shouldAddEntryAndPreserveExisting() {
        Event event = Event.of(TYPE, List.of(TAG), DATA)
                .withMetadata("first", "1")
                .withMetadata("second", "2");

        assertEquals(Map.of("first", "1", "second", "2"), event.metadata());
    }

    @Test
    void withMetadata_shouldReplaceEntryWithSameKey() {
        Event event = Event.of(TYPE, List.of(TAG), DATA)
                .withMetadata("key", "old")
                .withMetadata("key", "new");

        assertEquals(Map.of("key", "new"), event.metadata());
    }

    @Test
    void withMetadata_shouldPreserveMetadataAcrossWithId() {
        UUID newId = UUID.randomUUID();
        Event event = Event.of(TYPE, List.of(TAG), DATA)
                .withMetadata("key", "value")
                .withId(newId);

        assertEquals(newId, event.id());
        assertEquals(Map.of("key", "value"), event.metadata());
    }

    @Test
    void withMetadata_shouldThrowException_forNullKeyOrValue() {
        Event event = Event.of(TYPE, List.of(TAG), DATA);

        assertThrows(IllegalArgumentException.class, () -> event.withMetadata(null, "v"));
        assertThrows(IllegalArgumentException.class, () -> event.withMetadata("k", null));
    }

    @Test
    void constructor_shouldDefensivelyCopyTags() {
        List<String> mutableTags = List.of("a");

        Event event = new Event(TYPE, mutableTags, DATA, UUID.randomUUID());

        assertThrows(UnsupportedOperationException.class,
                () -> event.tags().add("b"));
    }

    @Test
    void constructor_shouldThrowException_whenTypeIsNull() {
        assertThrows(IllegalArgumentException.class,
                () -> new Event(null, List.of("a"), DATA, UUID.randomUUID()));
    }

    @Test
    void constructor_shouldThrowException_whenTypeIsBlank() {
        assertThrows(IllegalArgumentException.class,
                () -> new Event("   ", List.of("a"), DATA, UUID.randomUUID()));
    }

    @Test
    void constructor_shouldThrowException_whenTagsIsNull() {
        assertThrows(IllegalArgumentException.class,
                () -> new Event(TYPE, null, DATA, UUID.randomUUID()));
    }

    @Test
    void constructor_shouldThrowException_whenTagsIsEmpty() {
        assertThrows(IllegalArgumentException.class,
                () -> new Event(TYPE, List.of(), DATA, UUID.randomUUID()));
    }

    @Test
    void constructor_shouldThrowException_whenDataIsNull() {
        assertThrows(IllegalArgumentException.class,
                () -> new Event(TYPE, List.of("a"), null, UUID.randomUUID()));
    }

    @Test
    void constructor_shouldThrowException_whenIdIsNull() {
        assertThrows(IllegalArgumentException.class,
                () -> new Event(TYPE, List.of("a"), DATA, null));
    }

    @Test
    void of_shouldCreateEventWithGeneratedId_andMultipleTags() {
        Event event = Event.of(TYPE, List.of("a", "b"), DATA);

        assertEquals(TYPE, event.type());
        assertEquals(List.of("a", "b"), event.tags());
        assertArrayEquals(DATA, event.data());
        assertNotNull(event.id());
    }

    @Test
    void of_shouldCreateEventWithGeneratedId_andSingleTag() {
        Event event = Event.of(TYPE, TAG, DATA);

        assertEquals(TYPE, event.type());
        assertEquals(List.of(TAG), event.tags());
        assertArrayEquals(DATA, event.data());
        assertNotNull(event.id());
    }

    @Test
    void withIdFactory_shouldUseProvidedId() {
        UUID id = UUID.randomUUID();

        Event event = Event.withId(TYPE, List.of("a"), DATA, id);

        assertEquals(id, event.id());
    }

    @Test
    void withIdInstanceMethod_shouldReturnNewEventWithUpdatedId() {
        Event original = Event.of(TYPE, TAG, DATA);
        UUID newId = UUID.randomUUID();

        Event updated = original.withId(newId);

        assertNotSame(original, updated);
        assertEquals(newId, updated.id());
        assertEquals(original.type(), updated.type());
        assertEquals(original.tags(), updated.tags());
        assertArrayEquals(original.data(), updated.data());
    }

    @Nested
    class BuilderTest {

        private static final UUID ID = UUID.fromString("00000000-0000-0000-0000-000000000001");
        private static final byte[] PAYLOAD = "payload".getBytes(StandardCharsets.UTF_8);

        @Test
        void build_shouldEqualEventCreatedViaConstructor() {
            Event built = Event.builder()
                    .type("order-created")
                    .tags("order-123", "customer-7")
                    .data(PAYLOAD)
                    .id(ID)
                    .metadata("correlation-id", "abc")
                    .build();

            Event expected = new Event(
                    "order-created",
                    List.of("order-123", "customer-7"),
                    PAYLOAD,
                    ID,
                    Map.of("correlation-id", "abc")
            );

            assertEquals(expected, built);
        }

        @Test
        void build_shouldDefaultToRandomIdAndEmptyMetadata() {
            Event.Builder builder = Event.builder().type("t").tag("x").data(PAYLOAD);

            Event first = builder.build();
            Event second = builder.build();

            assertNotNull(first.id());
            assertNotEquals(first.id(), second.id());
            assertEquals(Map.of(), first.metadata());
        }

        @Test
        void tags_shouldAccumulateAcrossCalls() {
            Event event = Event.builder()
                    .type("t")
                    .tag("a")
                    .tags("b", "c")
                    .tags(List.of("d"))
                    .data(PAYLOAD)
                    .build();

            assertEquals(List.of("a", "b", "c", "d"), event.tags());
        }

        @Test
        void metadata_shouldAccumulateInInsertionOrderAndReplaceDuplicateKeys() {
            Map<String, String> more = new LinkedHashMap<>();
            more.put("b", "2");
            more.put("a", "replaced");

            Event event = Event.builder()
                    .type("t")
                    .tag("x")
                    .data(PAYLOAD)
                    .metadata("a", "1")
                    .metadata(more)
                    .metadata("c", "3")
                    .build();

            assertEquals(List.of("a", "b", "c"), List.copyOf(event.metadata().keySet()));
            assertEquals("replaced", event.metadata().get("a"));
        }

        @Test
        void dataString_shouldEncodeAsUtf8() {
            Event event = Event.builder().type("t").tag("x").data("héllo ✓").build();

            assertArrayEquals("héllo ✓".getBytes(StandardCharsets.UTF_8), event.data());
        }

        @Test
        void build_shouldApplyConstructorValidation() {
            var missingType = assertThrows(IllegalArgumentException.class,
                    () -> Event.builder().tag("x").data(PAYLOAD).build());
            assertEquals("type must not be null or blank", missingType.getMessage());

            var missingTags = assertThrows(IllegalArgumentException.class,
                    () -> Event.builder().type("t").data(PAYLOAD).build());
            assertEquals("tags must not be null or empty", missingTags.getMessage());

            var missingData = assertThrows(IllegalArgumentException.class,
                    () -> Event.builder().type("t").tag("x").build());
            assertEquals("data must not be null", missingData.getMessage());

            assertThrows(IllegalArgumentException.class,
                    () -> Event.builder().type("t").tag("x").data((String) null).build());
        }

        @Test
        void addingNullValues_shouldThrow() {
            Event.Builder builder = Event.builder();

            assertThrows(IllegalArgumentException.class, () -> builder.tag(null));
            assertThrows(IllegalArgumentException.class, () -> builder.tags((String[]) null));
            assertThrows(IllegalArgumentException.class, () -> builder.tags((List<String>) null));
            assertThrows(IllegalArgumentException.class, () -> builder.tags("a", null));
            assertThrows(IllegalArgumentException.class, () -> builder.metadata(null, "v"));
            assertThrows(IllegalArgumentException.class, () -> builder.metadata("k", null));
            assertThrows(IllegalArgumentException.class, () -> builder.metadata((Map<String, String>) null));
        }

        @Test
        void modifyingBuilderAfterBuild_shouldNotAffectBuiltEvent() {
            Event.Builder builder = Event.builder().type("t").tag("a").data(PAYLOAD).metadata("k", "v");
            Event event = builder.build();

            builder.tag("b").metadata("k2", "v2");

            assertEquals(List.of("a"), event.tags());
            assertEquals(Map.of("k", "v"), event.metadata());
        }
    }
}
