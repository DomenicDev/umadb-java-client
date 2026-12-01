package io.umadb.client;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class ReadRequestTest {

    private static final Query QUERY = Query.empty();

    @Test
    @DisplayName("all() should create request with defaults")
    void allShouldCreateRequestWithDefaults() {
        ReadRequest request = ReadRequest.all();

        assertNull(request.query());
        assertFalse(request.backwards());
        assertNull(request.limit());
        assertNull(request.batchSize());
        assertNull(request.after());
    }

    @Test
    @DisplayName("of() should create request with query")
    void ofShouldCreateRequestWithQuery() {
        ReadRequest request = ReadRequest.of(QUERY);

        assertEquals(QUERY, request.query());
        assertFalse(request.backwards());
        assertNull(request.limit());
        assertNull(request.batchSize());
        assertNull(request.after());
    }

    @Test
    @DisplayName("withAfter() should return request with updated after")
    void withAfterShouldReturnRequestWithUpdatedAfter() {
        ReadRequest request = ReadRequest.all().withAfter(100L);

        assertEquals(100L, request.after());
    }

    @Test
    @DisplayName("withLimit() should return request with updated limit")
    void withLimitShouldReturnRequestWithUpdatedLimit() {
        ReadRequest request = ReadRequest.all().withLimit(50);

        assertEquals(50, request.limit());
    }

    @Test
    @DisplayName("withDirection() should return request with updated direction")
    void withDirectionShouldReturnRequestWithUpdatedDirection() {
        ReadRequest request = ReadRequest.all().withDirection(true);

        assertTrue(request.backwards());
    }

    @Test
    @DisplayName("withBatchSize() should return request with updated batch size")
    void withBatchSizeShouldReturnRequestWithUpdatedBatchSize() {
        ReadRequest request = ReadRequest.all().withBatchSize(10);

        assertEquals(10, request.batchSize());
    }

    @Test
    @DisplayName("The with-methods should preserve the other fields")
    void withersShouldPreserveOtherFields() {
        ReadRequest request = ReadRequest.of(QUERY)
                .withAfter(5L)
                .withDirection(true)
                .withLimit(3)
                .withBatchSize(2);

        assertEquals(new ReadRequest(QUERY, true, 3, 2, 5L), request);
    }

    @Test
    @DisplayName("Constructor should throw exception for zero or negative limit")
    void constructorShouldThrowExceptionForZeroOrNegativeLimit() {
        assertThrows(IllegalArgumentException.class,
                () -> new ReadRequest(QUERY, null, 0, null, null));
        assertThrows(IllegalArgumentException.class,
                () -> new ReadRequest(QUERY, null, -1, null, null));
    }

    @Test
    @DisplayName("Constructor should throw exception for zero or negative batch size")
    void constructorShouldThrowExceptionForZeroOrNegativeBatchSize() {
        assertThrows(IllegalArgumentException.class,
                () -> new ReadRequest(QUERY, null, null, 0, null));
        assertThrows(IllegalArgumentException.class,
                () -> new ReadRequest(QUERY, null, null, -5, null));
    }

    @Test
    @DisplayName("Constructor should throw exception for negative after")
    void constructorShouldThrowExceptionForNegativeAfter() {
        var ex = assertThrows(IllegalArgumentException.class,
                () -> new ReadRequest(QUERY, null, null, null, -1L));
        assertEquals("after must be >= 0", ex.getMessage());
    }

    @Test
    @DisplayName("Constructor should accept after zero")
    void constructorShouldAcceptAfterZero() {
        assertEquals(0L, new ReadRequest(QUERY, null, null, null, 0L).after());
    }

    @Nested
    @DisplayName("Builder")
    class BuilderTest {

        @Test
        @DisplayName("An empty builder should equal all()")
        void emptyBuilderShouldEqualAll() {
            ReadRequest built = ReadRequest.builder().build();

            assertEquals(ReadRequest.all(), built);
            assertFalse(built.backwards());
        }

        @Test
        @DisplayName("build() should equal request created via constructor")
        void buildShouldEqualRequestCreatedViaConstructor() {
            ReadRequest built = ReadRequest.builder()
                    .query(QUERY)
                    .after(5L)
                    .backwards()
                    .limit(10)
                    .batchSize(3)
                    .build();

            assertEquals(new ReadRequest(QUERY, true, 10, 3, 5L), built);
        }

        @Test
        @DisplayName("The read direction should follow last call")
        void directionShouldFollowLastCall() {
            assertTrue(ReadRequest.builder().backwards().build().backwards());
            assertFalse(ReadRequest.builder().backwards().forwards().build().backwards());
            assertTrue(ReadRequest.builder().backwards(true).build().backwards());
            assertFalse(ReadRequest.builder().backwards(false).build().backwards());
        }

        @Test
        @DisplayName("build() should apply constructor validation")
        void buildShouldApplyConstructorValidation() {
            ReadRequest.Builder negativeAfter = ReadRequest.builder().after(-1L);
            ReadRequest.Builder zeroLimit = ReadRequest.builder().limit(0);
            ReadRequest.Builder zeroBatchSize = ReadRequest.builder().batchSize(0);

            assertThrows(IllegalArgumentException.class, negativeAfter::build);
            assertThrows(IllegalArgumentException.class, zeroLimit::build);
            assertThrows(IllegalArgumentException.class, zeroBatchSize::build);
        }
    }
}
