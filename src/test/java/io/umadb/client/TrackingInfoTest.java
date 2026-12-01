package io.umadb.client;

import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class TrackingInfoTest {

    private static final String SOURCE = "order-projection";

    @Test
    void of_shouldCreateTrackingInfo() {
        TrackingInfo trackingInfo = TrackingInfo.of(SOURCE, 42L);

        assertEquals(SOURCE, trackingInfo.source());
        assertEquals(42L, trackingInfo.position());
    }

    @Test
    void constructor_shouldAllowZeroPosition() {
        assertEquals(0L, new TrackingInfo(SOURCE, 0L).position());
    }

    @Test
    void constructor_shouldThrowException_forNullOrBlankSource() {
        assertThrows(IllegalArgumentException.class, () -> new TrackingInfo(null, 1L));
        assertThrows(IllegalArgumentException.class, () -> new TrackingInfo("   ", 1L));
    }

    @Test
    void constructor_shouldThrowException_forNegativePosition() {
        assertThrows(IllegalArgumentException.class, () -> new TrackingInfo(SOURCE, -1L));
    }

    @Test
    void at_shouldReturnTrackingInfoWithUpdatedPosition() {
        TrackingInfo advanced = TrackingInfo.of(SOURCE, 1L).at(99L);

        assertEquals(SOURCE, advanced.source());
        assertEquals(99L, advanced.position());
    }

    @Nested
    class BuilderTest {

        @Test
        void build_shouldEqualTrackingInfoOf() {
            TrackingInfo built = TrackingInfo.builder()
                    .source("order-projection")
                    .position(42L)
                    .build();

            assertEquals(TrackingInfo.of("order-projection", 42L), built);
        }

        @Test
        void build_shouldAcceptPositionZero() {
            TrackingInfo built = TrackingInfo.builder().source("s").position(0L).build();

            assertEquals(0L, built.position());
        }

        @Test
        void build_withoutPosition_shouldThrow() {
            var ex = assertThrows(IllegalArgumentException.class,
                    () -> TrackingInfo.builder().source("s").build());
            assertEquals("position must be set", ex.getMessage());
        }

        @Test
        void build_shouldApplyConstructorValidation() {
            var missingSource = assertThrows(IllegalArgumentException.class,
                    () -> TrackingInfo.builder().position(1L).build());
            assertEquals("source must not be null or blank", missingSource.getMessage());

            assertThrows(IllegalArgumentException.class,
                    () -> TrackingInfo.builder().source("s").position(-1L).build());
        }
    }
}
