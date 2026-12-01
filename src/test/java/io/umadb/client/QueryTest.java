package io.umadb.client;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class QueryTest {


    private static final QueryItem ITEM1 = new QueryItem(
            List.of("type1"),
            List.of("tag1")
    );
    private static final QueryItem ITEM2 = new QueryItem(
            List.of("type2"),
            List.of("tag2")
    );

    @Test
    @DisplayName("Constructor should allow empty list")
    void constructorShouldAllowEmptyList() {
        Query query = new Query(List.of());

        assertNotNull(query.items());
        assertTrue(query.items().isEmpty());
    }

    @Test
    @DisplayName("Constructor should throw exception when items is null")
    void constructorShouldThrowExceptionWhenItemsIsNull() {
        IllegalArgumentException exception =
                assertThrows(IllegalArgumentException.class,
                        () -> new Query(null));

        assertEquals("items must not be null", exception.getMessage());
    }

    @Test
    @DisplayName("The items list should be unmodifiable")
    void itemsListShouldBeUnmodifiable() {
        List<QueryItem> items = new Query(List.of(ITEM1)).items();

        assertThrows(UnsupportedOperationException.class,
                () -> items.add(ITEM2));
    }

    @Test
    @DisplayName("empty() should create empty query")
    void emptyShouldCreateEmptyQuery() {
        Query query = Query.empty();

        assertNotNull(query.items());
        assertTrue(query.items().isEmpty());
    }

    @Test
    @DisplayName("of(QueryItem) should create query with one item")
    void ofSingleItemShouldCreateQueryWithOneItem() {
        Query query = Query.of(ITEM1);

        assertEquals(List.of(ITEM1), query.items());
    }

    @Test
    @DisplayName("of(QueryItem) should throw exception when item is null")
    void ofSingleItemShouldThrowExceptionWhenItemIsNull() {
        assertThrows(IllegalArgumentException.class,
                () -> Query.of((QueryItem) null));
    }

    @Test
    @DisplayName("of(List) should create query with items")
    void ofListShouldCreateQueryWithItems() {
        Query query = Query.of(List.of(ITEM1, ITEM2));

        assertEquals(List.of(ITEM1, ITEM2), query.items());
    }

    @Test
    @DisplayName("and() should return new query with appended item")
    void andShouldReturnNewQueryWithAppendedItem() {
        Query original = Query.of(ITEM1);

        Query updated = original.and(ITEM2);

        assertNotSame(original, updated);
        assertEquals(List.of(ITEM1, ITEM2), updated.items());
        assertEquals(List.of(ITEM1), original.items());
    }

    @Test
    @DisplayName("and() should throw exception when item is null")
    void andShouldThrowExceptionWhenItemIsNull() {
        Query query = Query.empty();

        assertThrows(IllegalArgumentException.class,
                () -> query.and(null));
    }

    @Nested
    @DisplayName("Builder")
    class BuilderTest {

        private static final QueryItem CREATED = QueryItem.of(List.of("order-created"), List.of("order-123"));
        private static final QueryItem CANCELLED = QueryItem.of(List.of("order-cancelled"), List.of("order-123"));

        @Test
        @DisplayName("An empty builder should equal empty query")
        void emptyBuilderShouldEqualEmptyQuery() {
            assertEquals(Query.empty(), Query.builder().build());
        }

        @Test
        @DisplayName("item(QueryItem) should accumulate items in order")
        void itemShouldAccumulateItemsInOrder() {
            Query query = Query.builder()
                    .item(CREATED)
                    .items(CANCELLED, QueryItem.matchAll())
                    .items(List.of(CREATED))
                    .build();

            assertEquals(List.of(CREATED, CANCELLED, QueryItem.matchAll(), CREATED), query.items());
        }

        @Test
        @DisplayName("item(Consumer) should build equivalent item")
        void itemConsumerShouldBuildEquivalentItem() {
            Query viaConsumer = Query.builder()
                    .item(i -> i.type("order-created").tag("order-123"))
                    .item(i -> i.type("order-cancelled").tag("order-123"))
                    .build();

            assertEquals(Query.of(List.of(CREATED, CANCELLED)), viaConsumer);
        }

        @Test
        @DisplayName("Adding null values should throw")
        void addingNullValuesShouldThrow() {
            Query.Builder builder = Query.builder();

            assertThrows(IllegalArgumentException.class, () -> builder.item((QueryItem) null));
            assertThrows(IllegalArgumentException.class, () -> builder.item((java.util.function.Consumer<QueryItem.Builder>) null));
            assertThrows(IllegalArgumentException.class, () -> builder.items((QueryItem[]) null));
            assertThrows(IllegalArgumentException.class, () -> builder.items((List<QueryItem>) null));
            assertThrows(IllegalArgumentException.class, () -> builder.items(CREATED, null));
        }

        @Test
        @DisplayName("Modifying the builder after build() should not affect built query")
        void modifyingBuilderAfterBuildShouldNotAffectBuiltQuery() {
            Query.Builder builder = Query.builder().item(CREATED);
            Query query = builder.build();

            builder.item(CANCELLED);

            assertEquals(List.of(CREATED), query.items());
        }
    }
}
