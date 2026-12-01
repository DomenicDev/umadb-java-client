package io.umadb.client;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class TrackingInfoTest {

    private static final String SOURCE = "order-projection";

    @Test
    @DisplayName("of() should create TrackingInfo")
    void ofShouldCreateTrackingInfo() {
        TrackingInfo trackingInfo = TrackingInfo.of(SOURCE, 42L);

        assertEquals(SOURCE, trackingInfo.source());
        assertEquals(42L, trackingInfo.position());
    }

    @Test
    @DisplayName("Constructor should allow zero position")
    void constructorShouldAllowZeroPosition() {
        assertEquals(0L, new TrackingInfo(SOURCE, 0L).position());
    }

    @Test
    @DisplayName("Constructor should throw exception for null or blank source")
    void constructorShouldThrowExceptionForNullOrBlankSource() {
        assertThrows(IllegalArgumentException.class, () -> new TrackingInfo(null, 1L));
        assertThrows(IllegalArgumentException.class, () -> new TrackingInfo("   ", 1L));
    }

    @Test
    @DisplayName("Constructor should throw exception for negative position")
    void constructorShouldThrowExceptionForNegativePosition() {
        assertThrows(IllegalArgumentException.class, () -> new TrackingInfo(SOURCE, -1L));
    }

    @Test
    @DisplayName("at() should return TrackingInfo with updated position")
    void atShouldReturnTrackingInfoWithUpdatedPosition() {
        TrackingInfo advanced = TrackingInfo.of(SOURCE, 1L).at(99L);

        assertEquals(SOURCE, advanced.source());
        assertEquals(99L, advanced.position());
    }

    @Nested
    @DisplayName("Builder")
    class BuilderTest {

        @Test
        @DisplayName("build() should equal TrackingInfo.of()")
        void buildShouldEqualTrackingInfoOf() {
            TrackingInfo built = TrackingInfo.builder()
                    .source("order-projection")
                    .position(42L)
                    .build();

            assertEquals(TrackingInfo.of("order-projection", 42L), built);
        }

        @Test
        @DisplayName("build() should accept position zero")
        void buildShouldAcceptPositionZero() {
            TrackingInfo built = TrackingInfo.builder().source("s").position(0L).build();

            assertEquals(0L, built.position());
        }

        @Test
        @DisplayName("build() without position should throw")
        void buildWithoutPositionShouldThrow() {
            TrackingInfo.Builder withoutPosition = TrackingInfo.builder().source("s");
            var ex = assertThrows(IllegalArgumentException.class, withoutPosition::build);
            assertEquals("position must be set", ex.getMessage());
        }

        @Test
        @DisplayName("build() should apply constructor validation")
        void buildShouldApplyConstructorValidation() {
            TrackingInfo.Builder withoutSource = TrackingInfo.builder().position(1L);
            var missingSource = assertThrows(IllegalArgumentException.class, withoutSource::build);
            assertEquals("source must not be null or blank", missingSource.getMessage());

            TrackingInfo.Builder negativePosition = TrackingInfo.builder().source("s").position(-1L);
            assertThrows(IllegalArgumentException.class, negativePosition::build);
        }
    }
}
