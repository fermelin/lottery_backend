package ru.hackathon.lottery.service;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class CombinationValidatorTest {

    @Test
    void normalizesAnUnorderedValidCombination() {
        assertEquals(List.of(1, 7, 12, 24, 35, 49),
                CombinationValidator.normalize(List.of(49, 7, 1, 35, 12, 24)));
    }

    @Test
    void rejectsDuplicateNumbers() {
        assertThrows(ValidationException.class,
                () -> CombinationValidator.normalize(List.of(1, 1, 12, 24, 35, 49)));
    }

    @Test
    void rejectsNumbersOutsideAllowedRange() {
        assertThrows(ValidationException.class,
                () -> CombinationValidator.normalize(List.of(0, 7, 12, 24, 35, 49)));
    }
}
