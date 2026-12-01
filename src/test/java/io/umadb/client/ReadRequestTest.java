package io.umadb.client;

import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class ReadRequestTest {

    private static final Query QUERY = Query.empty();

    @Test
    void all_shouldCreateRequestWithDefaults() {
        ReadRequest request = ReadRequest.all();

        assertNull(request.query());
        assertNull(request.start());
        assertFalse(request.backwards());
        assertNull(request.limit());
        assertNull(request.batchSize());
    }

    @Test
    void of_shouldCreateRequestWithQuery() {
        ReadRequest request = ReadRequest.of(QUERY);

        assertEquals(QUERY, request.query());
        assertNull(request.start());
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
                    .start(5L)
                    .backwards()
                    .limit(10)
                    .batchSize(3)
                    .build();

            assertEquals(new ReadRequest(QUERY, 5L, true, 10, 3), built);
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
                    () -> ReadRequest.builder().limit(0).build());
            assertThrows(IllegalArgumentException.class,
                    () -> ReadRequest.builder().batchSize(0).build());
        }
    }
}
