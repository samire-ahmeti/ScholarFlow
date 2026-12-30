package com.scholarflow.review;

import java.math.BigDecimal;
import java.util.Map;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class ReviewServiceTest {
    final ReviewRepository repo = mock(ReviewRepository.class);
    final ReviewService service = new ReviewService(repo);
    @Test void calculatesFromCriteriaOnly() {
        when(repo.limits(1L,"a")).thenReturn(Map.of(7L,BigDecimal.TEN,9L,BigDecimal.TEN));
        assertTrue(service.score(1L,"a",Map.of("points_7","8.25","points_9","9","total","999")));
        verify(repo).complete(eq(1L),anyMap(),eq(new BigDecimal("17.25")),eq(""));
    }
    @Test void blocksInvalidOrMissingPoints() {
        when(repo.limits(1L,"a")).thenReturn(Map.of(7L,BigDecimal.TEN));
        for (String p : new String[]{"-1","10.01","1.234","","abc"}) {
            assertFalse(service.score(1L,"a",Map.of("points_7",p)));
        }
        verify(repo,never()).complete(anyLong(),anyMap(),any(),anyString());
    }
    @Test void blocksUnavailableReview() {
        when(repo.limits(1L,"b")).thenReturn(Map.of());
        assertFalse(service.score(1L,"b",Map.of("points_7","5")));
    }
}
