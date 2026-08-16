package ru.hackathon.lottery.service;

import java.util.List;

public final class CombinationValidator {
    private CombinationValidator() { }
    public static List<Integer> normalize(List<Integer> numbers) {
        if (numbers == null || numbers.size() != 6 || numbers.stream().anyMatch(n -> n == null || n < 1 || n > 49)
                || numbers.stream().distinct().count() != 6) {
            throw new ValidationException("Combination must contain 6 unique numbers from 1 to 49");
        }
        return numbers.stream().sorted().toList();
    }
}
