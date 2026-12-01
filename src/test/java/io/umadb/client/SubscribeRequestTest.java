package io.umadb.client;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class SubscribeRequestTest {

    private static final Query QUERY = Query.empty();

    @Test
    @DisplayName("all() should create request with defaults")
    void allShouldCreateRequestWithDefaults() {
        SubscribeRequest request = SubscribeRequest.all();

        assertNull(request.query());
        assertNull(request.after());
        assertNull(request.batchSize());
    }

    @Test
    @DisplayName("of() should create request with query")
    void ofShouldCreateRequestWithQuery() {
        SubscribeRequest request = SubscribeRequest.of(QUERY);

        assertEquals(QUERY, request.query());
        assertNull(request.after());
        assertNull(request.batchSize());
    }

    @Test
    @DisplayName("after() should return request with updated resume point")
    void afterShouldReturnRequestWithUpdatedResumePoint() {
        SubscribeRequest request = SubscribeRequest.of(QUERY).after(100L);

        assertEquals(QUERY, request.query());
        assertEquals(100L, request.after());
    }

    @Test
    @DisplayName("withBatchSize() should return request with updated batch size")
    void withBatchSizeShouldReturnRequestWithUpdatedBatchSize() {
        SubscribeRequest request = SubscribeRequest.all().withBatchSize(25);

        assertEquals(25, request.batchSize());
    }

    @Test
    @DisplayName("Constructor should throw exception for negative after")
    void constructorShouldThrowExceptionForNegativeAfter() {
        assertThrows(IllegalArgumentException.class,
                () -> new SubscribeRequest(QUERY, -1L, null));
    }

    @Test
    @DisplayName("Constructor should throw exception for zero or negative batch size")
    void constructorShouldThrowExceptionForZeroOrNegativeBatchSize() {
        assertThrows(IllegalArgumentException.class,
                () -> new SubscribeRequest(QUERY, null, 0));
        assertThrows(IllegalArgumentException.class,
                () -> new SubscribeRequest(QUERY, null, -5));
    }

    @Nested
    @DisplayName("Builder")
    class BuilderTest {

        @Test
        @DisplayName("An empty builder should equal all()")
        void emptyBuilderShouldEqualAll() {
            assertEquals(SubscribeRequest.all(), SubscribeRequest.builder().build());
        }

        @Test
        @DisplayName("build() should equal request created via factories")
        void buildShouldEqualRequestCreatedViaFactories() {
            SubscribeRequest built = SubscribeRequest.builder()
                    .query(QUERY)
                    .after(5L)
                    .batchSize(10)
                    .build();

            assertEquals(SubscribeRequest.of(QUERY).after(5L).withBatchSize(10), built);
        }

        @Test
        @DisplayName("build() should apply constructor validation")
        void buildShouldApplyConstructorValidation() {
            SubscribeRequest.Builder negativeAfter = SubscribeRequest.builder().after(-1L);
            SubscribeRequest.Builder zeroBatchSize = SubscribeRequest.builder().batchSize(0);

            assertThrows(IllegalArgumentException.class, negativeAfter::build);
            assertThrows(IllegalArgumentException.class, zeroBatchSize::build);
        }
    }
}
