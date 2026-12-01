package io.umadb.client;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class AppendConditionTest {

    private static final Query QUERY = new Query(List.of(new QueryItem(List.of("type1"), List.of("tag1"))));

    @Test
    @DisplayName("Constructor should create condition when arguments are valid")
    void constructorShouldCreateConditionWhenArgumentsAreValid() {
        AppendCondition condition = new AppendCondition(QUERY, 10L);

        assertEquals(QUERY, condition.failIfEventsMatch());
        assertEquals(10L, condition.after());
    }

    @Test
    @DisplayName("Constructor should allow null after")
    void constructorShouldAllowNullAfter() {
        AppendCondition condition = new AppendCondition(QUERY, null);

        assertEquals(QUERY, condition.failIfEventsMatch());
        assertNull(condition.after());
    }

    @Test
    @DisplayName("Constructor should throw exception when query is null")
    void constructorShouldThrowExceptionWhenQueryIsNull() {
        IllegalArgumentException exception =
                assertThrows(IllegalArgumentException.class,
                        () -> new AppendCondition(null, null));

        assertEquals("failIfEventsMatch must not be null", exception.getMessage());
    }

    @Test
    @DisplayName("Constructor should throw exception when after is negative")
    void constructorShouldThrowExceptionWhenAfterIsNegative() {
        IllegalArgumentException exception =
                assertThrows(IllegalArgumentException.class,
                        () -> new AppendCondition(QUERY, -1L));

        assertEquals("after must be >= 0", exception.getMessage());
    }

    @Test
    @DisplayName("failIfExists() should create condition without after")
    void failIfExistsShouldCreateConditionWithNullAfter() {
        AppendCondition condition = AppendCondition.failIfExists(QUERY);

        assertEquals(QUERY, condition.failIfEventsMatch());
        assertNull(condition.after());
    }

    @Test
    @DisplayName("failIfExists() should throw exception when query is null")
    void failIfExistsShouldThrowExceptionWhenQueryIsNull() {
        assertThrows(IllegalArgumentException.class,
                () -> AppendCondition.failIfExists(null));
    }

    @Test
    @DisplayName("failIfExistsAfter() should create condition with after value")
    void failIfExistsAfterShouldCreateConditionWithAfterValue() {
        AppendCondition condition =
                AppendCondition.failIfExistsAfter(QUERY, 42L);

        assertEquals(QUERY, condition.failIfEventsMatch());
        assertEquals(42L, condition.after());
    }

    @Test
    @DisplayName("failIfExistsAfter() should throw exception when after is negative")
    void failIfExistsAfterShouldThrowExceptionWhenAfterIsNegative() {
        assertThrows(IllegalArgumentException.class,
                () -> AppendCondition.failIfExistsAfter(QUERY, -5L));
    }

    @Test
    @DisplayName("after() should return new instance with updated after")
    void afterShouldReturnNewInstanceWithUpdatedAfter() {
        AppendCondition original =
                AppendCondition.failIfExists(QUERY);

        AppendCondition updated = original.after(100L);

        assertNotSame(original, updated);
        assertEquals(QUERY, updated.failIfEventsMatch());
        assertEquals(100L, updated.after());
        assertNull(original.after());
    }

    @Test
    @DisplayName("after() should throw exception when after is negative")
    void afterShouldThrowExceptionWhenAfterIsNegative() {
        AppendCondition condition =
                AppendCondition.failIfExists(QUERY);

        assertThrows(IllegalArgumentException.class,
                () -> condition.after(-1L));
    }

    @Nested
    @DisplayName("Builder")
    class BuilderTest {

        private static final Query CONFLICT_QUERY = Query.of(QueryItem.ofTags(List.of("order-123")));

        @Test
        @DisplayName("build() without after should equal failIfExists()")
        void buildWithoutAfterShouldEqualFailIfExists() {
            AppendCondition built = AppendCondition.builder()
                    .failIfEventsMatch(CONFLICT_QUERY)
                    .build();

            assertEquals(AppendCondition.failIfExists(CONFLICT_QUERY), built);
            assertNull(built.after());
        }

        @Test
        @DisplayName("build() with after should equal failIfExistsAfter()")
        void buildWithAfterShouldEqualFailIfExistsAfter() {
            AppendCondition built = AppendCondition.builder()
                    .failIfEventsMatch(CONFLICT_QUERY)
                    .after(42L)
                    .build();

            assertEquals(AppendCondition.failIfExistsAfter(CONFLICT_QUERY, 42L), built);
        }

        @Test
        @DisplayName("build() should apply constructor validation")
        void buildShouldApplyConstructorValidation() {
            AppendCondition.Builder withoutQuery = AppendCondition.builder().after(1L);
            var missingQuery = assertThrows(IllegalArgumentException.class, withoutQuery::build);
            assertEquals("failIfEventsMatch must not be null", missingQuery.getMessage());

            AppendCondition.Builder negativeAfter = AppendCondition.builder()
                    .failIfEventsMatch(CONFLICT_QUERY)
                    .after(-1L);
            assertThrows(IllegalArgumentException.class, negativeAfter::build);
        }
    }
}
