package org.credit.model;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("ScoringResult - Результат скоринга")
class ScoringResultTest {

    @Test
    void testConstructorTwoParams() {
        ScoringResult result = new ScoringResult(850, "Низкий риск");
        assertEquals(850, result.getScore());
        assertEquals("Низкий риск", result.getRiskCategory());
        assertFalse(result.isIncompleteData());
    }

    @Test
    void testConstructorFourParams() {
        ScoringResult result = new ScoringResult(850, "Низкий риск", true, List.of("f1", "f2"));
        assertTrue(result.isIncompleteData());
        assertEquals(2, result.getFactors().size());
    }

    @Test
    void testSetters() {
        ScoringResult result = new ScoringResult();
        result.setScore(750);
        result.setRiskCategory("Средний риск");
        result.setIncompleteData(true);

        assertEquals(750, result.getScore());
        assertEquals("Средний риск", result.getRiskCategory());
        assertTrue(result.isIncompleteData());
    }

    @Test
    void testNullFactors() {
        ScoringResult result = new ScoringResult();
        result.setFactors(null);
        assertNotNull(result.getFactors());
    }
}
