package io.umadb.client;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class QueryItemTest {

    @Test
    @DisplayName("Constructor should allow empty lists")
    void constructorShouldAllowEmptyLists() {
        QueryItem item = new QueryItem(List.of(), List.of());

        assertTrue(item.types().isEmpty());
        assertTrue(item.tags().isEmpty());
    }

    @Test
    @DisplayName("Constructor should throw exception when types is null")
    void constructorShouldThrowExceptionWhenTypesIsNull() {
        IllegalArgumentException exception =
                assertThrows(IllegalArgumentException.class,
                        () -> new QueryItem(null, List.of()));

        assertEquals("types must not be null", exception.getMessage());
    }

    @Test
    @DisplayName("Constructor should throw exception when tags is null")
    void constructorShouldThrowExceptionWhenTagsIsNull() {
        IllegalArgumentException exception =
                assertThrows(IllegalArgumentException.class,
                        () -> new QueryItem(List.of(), null));

        assertEquals("tags must not be null", exception.getMessage());
    }

    @Test
    @DisplayName("The types and tags lists should be unmodifiable")
    void listsShouldBeUnmodifiable() {
        QueryItem item = new QueryItem(List.of("type1"), List.of("tag1"));

        List<String> types = item.types();
        List<String> tags = item.tags();

        assertThrows(UnsupportedOperationException.class,
                () -> types.add("type2"));

        assertThrows(UnsupportedOperationException.class,
                () -> tags.add("tag2"));
    }

    @Test
    @DisplayName("matchAll() should create item with no constraints")
    void matchAllShouldCreateItemWithNoConstraints() {
        QueryItem item = QueryItem.matchAll();

        assertTrue(item.types().isEmpty());
        assertTrue(item.tags().isEmpty());
    }

    @Test
    @DisplayName("ofTypes() should create item with types only")
    void ofTypesShouldCreateItemWithTypesOnly() {
        QueryItem item = QueryItem.ofTypes(List.of("a", "b"));

        assertEquals(List.of("a", "b"), item.types());
        assertTrue(item.tags().isEmpty());
    }

    @Test
    @DisplayName("ofTags() should create item with tags only")
    void ofTagsShouldCreateItemWithTagsOnly() {
        QueryItem item = QueryItem.ofTags(List.of("x", "y"));

        assertTrue(item.types().isEmpty());
        assertEquals(List.of("x", "y"), item.tags());
    }

    @Test
    @DisplayName("of() should create item with types and tags")
    void ofShouldCreateItemWithTypesAndTags() {
        QueryItem item =
                QueryItem.of(List.of("type"), List.of("tag"));

        assertEquals(List.of("type"), item.types());
        assertEquals(List.of("tag"), item.tags());
    }

    @Nested
    @DisplayName("Builder")
    class BuilderTest {

        @Test
        @DisplayName("An empty builder should equal matchAll()")
        void emptyBuilderShouldEqualMatchAll() {
            assertEquals(QueryItem.matchAll(), QueryItem.builder().build());
        }

        @Test
        @DisplayName("build() should equal item created via factory")
        void buildShouldEqualItemCreatedViaFactory() {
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
        @DisplayName("Adding null values should throw")
        void addingNullValuesShouldThrow() {
            QueryItem.Builder builder = QueryItem.builder();

            assertThrows(IllegalArgumentException.class, () -> builder.type(null));
            assertThrows(IllegalArgumentException.class, () -> builder.types((String[]) null));
            assertThrows(IllegalArgumentException.class, () -> builder.types("a", null));
            assertThrows(IllegalArgumentException.class, () -> builder.tag(null));
            assertThrows(IllegalArgumentException.class, () -> builder.tags((List<String>) null));
            assertThrows(IllegalArgumentException.class, () -> builder.tags("a", null));
        }

        @Test
        @DisplayName("Modifying the builder after build() should not affect built item")
        void modifyingBuilderAfterBuildShouldNotAffectBuiltItem() {
            QueryItem.Builder builder = QueryItem.builder().type("a").tag("x");
            QueryItem item = builder.build();

            builder.type("b").tag("y");

            assertEquals(List.of("a"), item.types());
            assertEquals(List.of("x"), item.tags());
        }
    }
}
