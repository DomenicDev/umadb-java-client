package io.umadb.client;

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
    void constructor_shouldAllowEmptyList() {
        Query query = new Query(List.of());

        assertNotNull(query.items());
        assertTrue(query.items().isEmpty());
    }

    @Test
    void constructor_shouldThrowException_whenItemsIsNull() {
        IllegalArgumentException exception =
                assertThrows(IllegalArgumentException.class,
                        () -> new Query(null));

        assertEquals("items must not be null", exception.getMessage());
    }

    @Test
    void itemsList_shouldBeUnmodifiable() {
        Query query = new Query(List.of(ITEM1));

        assertThrows(UnsupportedOperationException.class,
                () -> query.items().add(ITEM2));
    }

    @Test
    void empty_shouldCreateEmptyQuery() {
        Query query = Query.empty();

        assertNotNull(query.items());
        assertTrue(query.items().isEmpty());
    }

    @Test
    void ofSingleItem_shouldCreateQueryWithOneItem() {
        Query query = Query.of(ITEM1);

        assertEquals(List.of(ITEM1), query.items());
    }

    @Test
    void ofSingleItem_shouldThrowException_whenItemIsNull() {
        assertThrows(IllegalArgumentException.class,
                () -> Query.of((QueryItem) null));
    }

    @Test
    void ofList_shouldCreateQueryWithItems() {
        Query query = Query.of(List.of(ITEM1, ITEM2));

        assertEquals(List.of(ITEM1, ITEM2), query.items());
    }

    @Test
    void and_shouldReturnNewQueryWithAppendedItem() {
        Query original = Query.of(ITEM1);

        Query updated = original.and(ITEM2);

        assertNotSame(original, updated);
        assertEquals(List.of(ITEM1, ITEM2), updated.items());
        assertEquals(List.of(ITEM1), original.items());
    }

    @Test
    void and_shouldThrowException_whenItemIsNull() {
        Query query = Query.empty();

        assertThrows(IllegalArgumentException.class,
                () -> query.and(null));
    }

    @Nested
    class BuilderTest {

        private static final QueryItem CREATED = QueryItem.of(List.of("order-created"), List.of("order-123"));
        private static final QueryItem CANCELLED = QueryItem.of(List.of("order-cancelled"), List.of("order-123"));

        @Test
        void emptyBuilder_shouldEqualEmptyQuery() {
            assertEquals(Query.empty(), Query.builder().build());
        }

        @Test
        void item_shouldAccumulateItemsInOrder() {
            Query query = Query.builder()
                    .item(CREATED)
                    .items(CANCELLED, QueryItem.matchAll())
                    .items(List.of(CREATED))
                    .build();

            assertEquals(List.of(CREATED, CANCELLED, QueryItem.matchAll(), CREATED), query.items());
        }

        @Test
        void itemConsumer_shouldBuildEquivalentItem() {
            Query viaConsumer = Query.builder()
                    .item(i -> i.type("order-created").tag("order-123"))
                    .item(i -> i.type("order-cancelled").tag("order-123"))
                    .build();

            assertEquals(Query.of(List.of(CREATED, CANCELLED)), viaConsumer);
        }

        @Test
        void addingNullValues_shouldThrow() {
            Query.Builder builder = Query.builder();

            assertThrows(IllegalArgumentException.class, () -> builder.item((QueryItem) null));
            assertThrows(IllegalArgumentException.class, () -> builder.item((java.util.function.Consumer<QueryItem.Builder>) null));
            assertThrows(IllegalArgumentException.class, () -> builder.items((QueryItem[]) null));
            assertThrows(IllegalArgumentException.class, () -> builder.items((List<QueryItem>) null));
            assertThrows(IllegalArgumentException.class, () -> builder.items(CREATED, null));
        }

        @Test
        void modifyingBuilderAfterBuild_shouldNotAffectBuiltQuery() {
            Query.Builder builder = Query.builder().item(CREATED);
            Query query = builder.build();

            builder.item(CANCELLED);

            assertEquals(List.of(CREATED), query.items());
        }
    }
}
