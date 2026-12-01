package io.umadb.client;

import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

@SuppressWarnings("deprecation") // deliberately covers the deprecated start position too
class ReadRequestTest {

    private static final Query QUERY = Query.empty();

    @Test
    void all_shouldCreateRequestWithDefaults() {
        ReadRequest request = ReadRequest.all();

        assertNull(request.query());
        assertNull(request.start());
        assertNull(request.after());
        assertFalse(request.backwards());
        assertNull(request.limit());
        assertNull(request.batchSize());
    }

    @Test
    void of_shouldCreateRequestWithQuery() {
        ReadRequest request = ReadRequest.of(QUERY);

        assertEquals(QUERY, request.query());
        assertNull(request.start());
        assertNull(request.after());
        assertFalse(request.backwards());
        assertNull(request.limit());
        assertNull(request.batchSize());
    }

    @Test
    void withStart_shouldReturnRequestWithUpdatedStart() {
        ReadRequest request = ReadRequest.all().withStart(100L);

        assertEquals(100L, request.start());
    }

    @Test
    void withAfter_shouldReturnRequestWithUpdatedAfter() {
        ReadRequest request = ReadRequest.all().withAfter(100L);

        assertEquals(100L, request.after());
        assertNull(request.start());
    }

    @Test
    void withAfterAndWithStart_shouldReplaceEachOther() {
        ReadRequest afterThenStart = ReadRequest.all().withAfter(5L).withStart(7L);
        ReadRequest startThenAfter = ReadRequest.all().withStart(7L).withAfter(5L);

        assertEquals(7L, afterThenStart.start());
        assertNull(afterThenStart.after());
        assertEquals(5L, startThenAfter.after());
        assertNull(startThenAfter.start());
    }

    @Test
    void otherWithers_shouldPreserveAfter() {
        ReadRequest request = ReadRequest.all()
                .withAfter(5L)
                .withDirection(true)
                .withLimit(3)
                .withBatchSize(2);

        assertEquals(new ReadRequest(null, null, true, 3, 2, 5L), request);
    }

    @Test
    void fiveArgumentConstructor_shouldLeaveAfterUnset() {
        assertEquals(
                new ReadRequest(QUERY, 1L, false, 10, 5, null),
                new ReadRequest(QUERY, 1L, false, 10, 5)
        );
    }

    @Test
    void constructor_shouldThrowException_forNegativeAfter() {
        var ex = assertThrows(IllegalArgumentException.class,
                () -> new ReadRequest(QUERY, null, null, null, null, -1L));
        assertEquals("after must be >= 0", ex.getMessage());
    }

    @Test
    void constructor_shouldThrowException_whenStartAndAfterAreBothSet() {
        var ex = assertThrows(IllegalArgumentException.class,
                () -> new ReadRequest(QUERY, 1L, null, null, null, 2L));
        assertEquals("start and after must not both be set", ex.getMessage());
    }

    @Test
    void withLimit_shouldReturnRequestWithUpdatedLimit() {
        ReadRequest request = ReadRequest.all().withLimit(50);

        assertEquals(50, request.limit());
    }

    @Test
    void withDirection_shouldReturnRequestWithUpdatedDirection() {
        ReadRequest request = ReadRequest.all().withDirection(true);

        assertTrue(request.backwards());
    }

    @Test
    void withBatchSize_shouldReturnRequestWithUpdatedBatchSize() {
        ReadRequest request = ReadRequest.all().withBatchSize(10);

        assertEquals(10, request.batchSize());
    }

    @Test
    void constructor_shouldThrowException_forNegativeStart() {
        assertThrows(IllegalArgumentException.class,
                () -> new ReadRequest(QUERY, -1L, null, null, null));
    }

    @Test
    void constructor_shouldThrowException_forZeroOrNegativeLimit() {
        assertThrows(IllegalArgumentException.class,
                () -> new ReadRequest(QUERY, null, null, 0, null));
        assertThrows(IllegalArgumentException.class,
                () -> new ReadRequest(QUERY, null, null, -1, null));
    }

    @Test
    void constructor_shouldThrowException_forZeroOrNegativeBatchSize() {
        assertThrows(IllegalArgumentException.class,
                () -> new ReadRequest(QUERY, null, null, null, 0));
        assertThrows(IllegalArgumentException.class,
                () -> new ReadRequest(QUERY, null, null, null, -5));
    }

    @Nested
    class BuilderTest {

        @Test
        void emptyBuilder_shouldEqualAll() {
            ReadRequest built = ReadRequest.builder().build();

            assertEquals(ReadRequest.all(), built);
            assertFalse(built.backwards());
        }

        @Test
        void build_shouldEqualRequestCreatedViaConstructor() {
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
        void build_withDeprecatedStart_shouldEqualRequestCreatedViaConstructor() {
            ReadRequest built = ReadRequest.builder().query(QUERY).start(5L).build();

            assertEquals(new ReadRequest(QUERY, 5L, false, null, null), built);
        }

        @Test
        void afterAndStart_shouldReplaceEachOther() {
            ReadRequest afterWins = ReadRequest.builder().start(7L).after(5L).build();
            ReadRequest startWins = ReadRequest.builder().after(5L).start(7L).build();

            assertEquals(5L, afterWins.after());
            assertNull(afterWins.start());
            assertEquals(7L, startWins.start());
            assertNull(startWins.after());
        }

        @Test
        void direction_shouldFollowLastCall() {
            assertTrue(ReadRequest.builder().backwards().build().backwards());
            assertFalse(ReadRequest.builder().backwards().forwards().build().backwards());
            assertTrue(ReadRequest.builder().backwards(true).build().backwards());
            assertFalse(ReadRequest.builder().backwards(false).build().backwards());
        }

        @Test
        void build_shouldApplyConstructorValidation() {
            assertThrows(IllegalArgumentException.class,
                    () -> ReadRequest.builder().start(-1L).build());
            assertThrows(IllegalArgumentException.class,
                    () -> ReadRequest.builder().after(-1L).build());
            assertThrows(IllegalArgumentException.class,
                    () -> ReadRequest.builder().limit(0).build());
            assertThrows(IllegalArgumentException.class,
                    () -> ReadRequest.builder().batchSize(0).build());
        }
    }
}
