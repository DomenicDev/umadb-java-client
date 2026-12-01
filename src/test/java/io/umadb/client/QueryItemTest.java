package io.umadb.client;

import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class QueryItemTest {

    @Test
    void constructor_shouldAllowEmptyLists() {
        QueryItem item = new QueryItem(List.of(), List.of());

        assertTrue(item.types().isEmpty());
        assertTrue(item.tags().isEmpty());
    }

    @Test
    void constructor_shouldThrowException_whenTypesIsNull() {
        IllegalArgumentException exception =
                assertThrows(IllegalArgumentException.class,
                        () -> new QueryItem(null, List.of()));

        assertEquals("types must not be null", exception.getMessage());
    }

    @Test
    void constructor_shouldThrowException_whenTagsIsNull() {
        IllegalArgumentException exception =
                assertThrows(IllegalArgumentException.class,
                        () -> new QueryItem(List.of(), null));

        assertEquals("tags must not be null", exception.getMessage());
    }

    @Test
    void lists_shouldBeUnmodifiable() {
        QueryItem item = new QueryItem(List.of("type1"), List.of("tag1"));

        assertThrows(UnsupportedOperationException.class,
                () -> item.types().add("type2"));

        assertThrows(UnsupportedOperationException.class,
                () -> item.tags().add("tag2"));
    }

    @Test
    void matchAll_shouldCreateItemWithNoConstraints() {
        QueryItem item = QueryItem.matchAll();

        assertTrue(item.types().isEmpty());
        assertTrue(item.tags().isEmpty());
    }

    @Test
    void ofTypes_shouldCreateItemWithTypesOnly() {
        QueryItem item = QueryItem.ofTypes(List.of("a", "b"));

        assertEquals(List.of("a", "b"), item.types());
        assertTrue(item.tags().isEmpty());
    }

    @Test
    void ofTags_shouldCreateItemWithTagsOnly() {
        QueryItem item = QueryItem.ofTags(List.of("x", "y"));

        assertTrue(item.types().isEmpty());
        assertEquals(List.of("x", "y"), item.tags());
    }

    @Test
    void of_shouldCreateItemWithTypesAndTags() {
        QueryItem item =
                QueryItem.of(List.of("type"), List.of("tag"));

        assertEquals(List.of("type"), item.types());
        assertEquals(List.of("tag"), item.tags());
    }

    @Nested
    class BuilderTest {

        @Test
        void emptyBuilder_shouldEqualMatchAll() {
            assertEquals(QueryItem.matchAll(), QueryItem.builder().build());
        }

        @Test
        void build_shouldEqualItemCreatedViaFactory() {
            QueryItem built = QueryItem.builder()
                    .type("order-created")
                    .types("order-updated", "order-cancelled")
                    .types(List.of("order-shipped"))
                    .tag("order-123")
                    .tags("tenant-1")
                    .tags(List.of("region-eu"))
                    .build();

            QueryItem expected = QueryItem.of(
                    List.of("order-created", "order-updated", "order-cancelled", "order-shipped"),
                    List.of("order-123", "tenant-1", "region-eu")
            );

            assertEquals(expected, built);
        }

        @Test
        void addingNullValues_shouldThrow() {
            QueryItem.Builder builder = QueryItem.builder();

            assertThrows(IllegalArgumentException.class, () -> builder.type(null));
            assertThrows(IllegalArgumentException.class, () -> builder.types((String[]) null));
            assertThrows(IllegalArgumentException.class, () -> builder.types("a", null));
            assertThrows(IllegalArgumentException.class, () -> builder.tag(null));
            assertThrows(IllegalArgumentException.class, () -> builder.tags((List<String>) null));
            assertThrows(IllegalArgumentException.class, () -> builder.tags("a", null));
        }

        @Test
        void modifyingBuilderAfterBuild_shouldNotAffectBuiltItem() {
            QueryItem.Builder builder = QueryItem.builder().type("a").tag("x");
            QueryItem item = builder.build();

            builder.type("b").tag("y");

            assertEquals(List.of("a"), item.types());
            assertEquals(List.of("x"), item.tags());
        }
    }
}
