package io.umadb.client;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

@SuppressWarnings("deprecation") // deliberately covers the deprecated start position too
class ReadRequestTest {

    private static final Query QUERY = Query.empty();

    @Test
    @DisplayName("all() should create request with defaults")
    void allShouldCreateRequestWithDefaults() {
        ReadRequest request = ReadRequest.all();

        assertNull(request.query());
        assertNull(request.start());
        assertNull(request.after());
        assertFalse(request.backwards());
        assertNull(request.limit());
        assertNull(request.batchSize());
    }

    @Test
    @DisplayName("of() should create request with query")
    void ofShouldCreateRequestWithQuery() {
        ReadRequest request = ReadRequest.of(QUERY);

        assertEquals(QUERY, request.query());
        assertNull(request.start());
        assertNull(request.after());
        assertFalse(request.backwards());
        assertNull(request.limit());
        assertNull(request.batchSize());
    }

    @Test
    @DisplayName("withStart() should return request with updated start")
    void withStartShouldReturnRequestWithUpdatedStart() {
        ReadRequest request = ReadRequest.all().withStart(100L);

        assertEquals(100L, request.start());
    }

    @Test
    @DisplayName("withAfter() should return request with updated after")
    void withAfterShouldReturnRequestWithUpdatedAfter() {
        ReadRequest request = ReadRequest.all().withAfter(100L);

        assertEquals(100L, request.after());
        assertNull(request.start());
    }

    @Test
    @DisplayName("withAfter() and withStart() should replace each other")
    void withAfterAndWithStartShouldReplaceEachOther() {
        ReadRequest afterThenStart = ReadRequest.all().withAfter(5L).withStart(7L);
        ReadRequest startThenAfter = ReadRequest.all().withStart(7L).withAfter(5L);

        assertEquals(7L, afterThenStart.start());
        assertNull(afterThenStart.after());
        assertEquals(5L, startThenAfter.after());
        assertNull(startThenAfter.start());
    }

    @Test
    @DisplayName("The other with-methods should preserve after")
    void otherWithersShouldPreserveAfter() {
        ReadRequest request = ReadRequest.all()
                .withAfter(5L)
                .withDirection(true)
                .withLimit(3)
                .withBatchSize(2);

        assertEquals(new ReadRequest(null, null, true, 3, 2, 5L), request);
    }

    @Test
    @DisplayName("The five-argument constructor should leave after unset")
    void fiveArgumentConstructorShouldLeaveAfterUnset() {
        assertEquals(
                new ReadRequest(QUERY, 1L, false, 10, 5, null),
                new ReadRequest(QUERY, 1L, false, 10, 5)
        );
    }

    @Test
    @DisplayName("Constructor should throw exception for negative after")
    void constructorShouldThrowExceptionForNegativeAfter() {
        var ex = assertThrows(IllegalArgumentException.class,
                () -> new ReadRequest(QUERY, null, null, null, null, -1L));
        assertEquals("after must be >= 0", ex.getMessage());
    }

    @Test
    @DisplayName("Constructor should throw exception when start and after are both set")
    void constructorShouldThrowExceptionWhenStartAndAfterAreBothSet() {
        var ex = assertThrows(IllegalArgumentException.class,
                () -> new ReadRequest(QUERY, 1L, null, null, null, 2L));
        assertEquals("start and after must not both be set", ex.getMessage());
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
    @DisplayName("Constructor should throw exception for negative start")
    void constructorShouldThrowExceptionForNegativeStart() {
        assertThrows(IllegalArgumentException.class,
                () -> new ReadRequest(QUERY, -1L, null, null, null));
    }

    @Test
    @DisplayName("Constructor should throw exception for zero or negative limit")
    void constructorShouldThrowExceptionForZeroOrNegativeLimit() {
        assertThrows(IllegalArgumentException.class,
                () -> new ReadRequest(QUERY, null, null, 0, null));
        assertThrows(IllegalArgumentException.class,
                () -> new ReadRequest(QUERY, null, null, -1, null));
    }

    @Test
    @DisplayName("Constructor should throw exception for zero or negative batch size")
    void constructorShouldThrowExceptionForZeroOrNegativeBatchSize() {
        assertThrows(IllegalArgumentException.class,
                () -> new ReadRequest(QUERY, null, null, null, 0));
        assertThrows(IllegalArgumentException.class,
                () -> new ReadRequest(QUERY, null, null, null, -5));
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

            assertEquals(new ReadRequest(QUERY, null, true, 10, 3, 5L), built);
        }

        @Test
        @DisplayName("build() with deprecated start should equal request created via constructor")
        void buildWithDeprecatedStartShouldEqualRequestCreatedViaConstructor() {
            ReadRequest built = ReadRequest.builder().query(QUERY).start(5L).build();

            assertEquals(new ReadRequest(QUERY, 5L, false, null, null), built);
        }

        @Test
        @DisplayName("after() and start() should replace each other")
        void afterAndStartShouldReplaceEachOther() {
            ReadRequest afterWins = ReadRequest.builder().start(7L).after(5L).build();
            ReadRequest startWins = ReadRequest.builder().after(5L).start(7L).build();

            assertEquals(5L, afterWins.after());
            assertNull(afterWins.start());
            assertEquals(7L, startWins.start());
            assertNull(startWins.after());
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
            ReadRequest.Builder negativeStart = ReadRequest.builder().start(-1L);
            ReadRequest.Builder negativeAfter = ReadRequest.builder().after(-1L);
            ReadRequest.Builder zeroLimit = ReadRequest.builder().limit(0);
            ReadRequest.Builder zeroBatchSize = ReadRequest.builder().batchSize(0);

            assertThrows(IllegalArgumentException.class, negativeStart::build);
            assertThrows(IllegalArgumentException.class, negativeAfter::build);
            assertThrows(IllegalArgumentException.class, zeroLimit::build);
            assertThrows(IllegalArgumentException.class, zeroBatchSize::build);
        }
    }
}
