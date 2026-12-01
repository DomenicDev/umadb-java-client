package io.umadb.client;

import org.junit.jupiter.api.DisplayName;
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
    private static final byte[] DATA = {1, 2, 3};
    private static final List<String> TAGS = List.of("a");
    private static final UUID EVENT_ID = UUID.randomUUID();

    @Test
    @DisplayName("Constructor should create event when all fields are valid")
    void constructorShouldCreateEventWhenAllFieldsAreValid() {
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
    @DisplayName("Constructor should treat null metadata as empty")
    void constructorShouldTreatNullMetadataAsEmpty() {
        Event event = new Event(TYPE, List.of(TAG), DATA, UUID.randomUUID(), null);

        assertEquals(Map.of(), event.metadata());
    }

    @Test
    @DisplayName("Constructor should defensively copy metadata")
    void constructorShouldDefensivelyCopyMetadata() {
        var mutableMetadata = new LinkedHashMap<String, String>();
        mutableMetadata.put("k", "v");

        Event event = new Event(TYPE, List.of(TAG), DATA, UUID.randomUUID(), mutableMetadata);
        mutableMetadata.put("added-later", "should-not-appear");

        Map<String, String> metadata = event.metadata();
        assertEquals(Map.of("k", "v"), metadata);
        assertThrows(UnsupportedOperationException.class,
                () -> metadata.put("x", "y"));
    }

    @Test
    @DisplayName("withMetadata() should add entry and preserve existing")
    void withMetadataShouldAddEntryAndPreserveExisting() {
        Event event = Event.of(TYPE, List.of(TAG), DATA)
                .withMetadata("first", "1")
                .withMetadata("second", "2");

        assertEquals(Map.of("first", "1", "second", "2"), event.metadata());
    }

    @Test
    @DisplayName("withMetadata() should replace entry with same key")
    void withMetadataShouldReplaceEntryWithSameKey() {
        Event event = Event.of(TYPE, List.of(TAG), DATA)
                .withMetadata("key", "old")
                .withMetadata("key", "new");

        assertEquals(Map.of("key", "new"), event.metadata());
    }

    @Test
    @DisplayName("withMetadata() should preserve metadata across withId()")
    void withMetadataShouldPreserveMetadataAcrossWithId() {
        UUID newId = UUID.randomUUID();
        Event event = Event.of(TYPE, List.of(TAG), DATA)
                .withMetadata("key", "value")
                .withId(newId);

        assertEquals(newId, event.id());
        assertEquals(Map.of("key", "value"), event.metadata());
    }

    @Test
    @DisplayName("withMetadata() should throw exception for null key or value")
    void withMetadataShouldThrowExceptionForNullKeyOrValue() {
        Event event = Event.of(TYPE, List.of(TAG), DATA);

        assertThrows(IllegalArgumentException.class, () -> event.withMetadata(null, "v"));
        assertThrows(IllegalArgumentException.class, () -> event.withMetadata("k", null));
    }

    @Test
    @DisplayName("Constructor should defensively copy tags")
    void constructorShouldDefensivelyCopyTags() {
        List<String> mutableTags = List.of("a");

        List<String> tags = new Event(TYPE, mutableTags, DATA, UUID.randomUUID()).tags();

        assertThrows(UnsupportedOperationException.class,
                () -> tags.add("b"));
    }

    @Test
    @DisplayName("Constructor should throw exception when type is null")
    void constructorShouldThrowExceptionWhenTypeIsNull() {
        assertThrows(IllegalArgumentException.class,
                () -> new Event(null, TAGS, DATA, EVENT_ID));
    }

    @Test
    @DisplayName("Constructor should throw exception when type is blank")
    void constructorShouldThrowExceptionWhenTypeIsBlank() {
        assertThrows(IllegalArgumentException.class,
                () -> new Event("   ", TAGS, DATA, EVENT_ID));
    }

    @Test
    @DisplayName("Constructor should throw exception when tags is null")
    void constructorShouldThrowExceptionWhenTagsIsNull() {
        assertThrows(IllegalArgumentException.class,
                () -> new Event(TYPE, null, DATA, EVENT_ID));
    }

    @Test
    @DisplayName("Constructor should throw exception when tags is empty")
    void constructorShouldThrowExceptionWhenTagsIsEmpty() {
        assertThrows(IllegalArgumentException.class,
                () -> new Event(TYPE, List.of(), DATA, EVENT_ID));
    }

    @Test
    @DisplayName("Constructor should throw exception when data is null")
    void constructorShouldThrowExceptionWhenDataIsNull() {
        assertThrows(IllegalArgumentException.class,
                () -> new Event(TYPE, TAGS, null, EVENT_ID));
    }

    @Test
    @DisplayName("Constructor should throw exception when ID is null")
    void constructorShouldThrowExceptionWhenIdIsNull() {
        assertThrows(IllegalArgumentException.class,
                () -> new Event(TYPE, TAGS, DATA, null));
    }

    @Test
    @DisplayName("of() should create event with generated ID and multiple tags")
    void ofShouldCreateEventWithGeneratedIdAndMultipleTags() {
        Event event = Event.of(TYPE, List.of("a", "b"), DATA);

        assertEquals(TYPE, event.type());
        assertEquals(List.of("a", "b"), event.tags());
        assertArrayEquals(DATA, event.data());
        assertNotNull(event.id());
    }

    @Test
    @DisplayName("of() should create event with generated ID and single tag")
    void ofShouldCreateEventWithGeneratedIdAndSingleTag() {
        Event event = Event.of(TYPE, TAG, DATA);

        assertEquals(TYPE, event.type());
        assertEquals(List.of(TAG), event.tags());
        assertArrayEquals(DATA, event.data());
        assertNotNull(event.id());
    }

    @Test
    @DisplayName("The static withId() factory should use provided ID")
    void withIdFactoryShouldUseProvidedId() {
        UUID id = UUID.randomUUID();

        Event event = Event.withId(TYPE, List.of("a"), DATA, id);

        assertEquals(id, event.id());
    }

    @Test
    @DisplayName("withId(UUID) should return new event with updated ID")
    void withIdInstanceMethodShouldReturnNewEventWithUpdatedId() {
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
    @DisplayName("Builder")
    class BuilderTest {

        private static final UUID ID = UUID.fromString("00000000-0000-0000-0000-000000000001");
        private static final byte[] PAYLOAD = "payload".getBytes(StandardCharsets.UTF_8);

        @Test
        @DisplayName("build() should equal event created via constructor")
        void buildShouldEqualEventCreatedViaConstructor() {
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
        @DisplayName("build() should default to random ID and empty metadata")
        void buildShouldDefaultToRandomIdAndEmptyMetadata() {
            Event.Builder builder = Event.builder().type("t").tag("x").data(PAYLOAD);

            Event first = builder.build();
            Event second = builder.build();

            assertNotNull(first.id());
            assertNotEquals(first.id(), second.id());
            assertEquals(Map.of(), first.metadata());
        }

        @Test
        @DisplayName("tags() should accumulate across calls")
        void tagsShouldAccumulateAcrossCalls() {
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
        @DisplayName("metadata() should accumulate in insertion order and replace duplicate keys")
        void metadataShouldAccumulateInInsertionOrderAndReplaceDuplicateKeys() {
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
        @DisplayName("data(String) should encode as UTF-8")
        void dataStringShouldEncodeAsUtf8() {
            Event event = Event.builder().type("t").tag("x").data("héllo ✓").build();

            assertArrayEquals("héllo ✓".getBytes(StandardCharsets.UTF_8), event.data());
        }

        @Test
        @DisplayName("build() should apply constructor validation")
        void buildShouldApplyConstructorValidation() {
            Event.Builder withoutType = Event.builder().tag("x").data(PAYLOAD);
            var missingType = assertThrows(IllegalArgumentException.class, withoutType::build);
            assertEquals("type must not be null or blank", missingType.getMessage());

            Event.Builder withoutTags = Event.builder().type("t").data(PAYLOAD);
            var missingTags = assertThrows(IllegalArgumentException.class, withoutTags::build);
            assertEquals("tags must not be null or empty", missingTags.getMessage());

            Event.Builder withoutData = Event.builder().type("t").tag("x");
            var missingData = assertThrows(IllegalArgumentException.class, withoutData::build);
            assertEquals("data must not be null", missingData.getMessage());

            Event.Builder withNullStringData = Event.builder().type("t").tag("x").data((String) null);
            assertThrows(IllegalArgumentException.class, withNullStringData::build);
        }

        @Test
        @DisplayName("Adding null values should throw")
        void addingNullValuesShouldThrow() {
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
        @DisplayName("Modifying the builder after build() should not affect built event")
        void modifyingBuilderAfterBuildShouldNotAffectBuiltEvent() {
            Event.Builder builder = Event.builder().type("t").tag("a").data(PAYLOAD).metadata("k", "v");
            Event event = builder.build();

            builder.tag("b").metadata("k2", "v2");

            assertEquals(List.of("a"), event.tags());
            assertEquals(Map.of("k", "v"), event.metadata());
        }
    }
}
