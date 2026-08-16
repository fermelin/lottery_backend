package ru.hackathon.lottery.service;

import java.security.SecureRandom;
import java.util.List;

public class RandomWinningNumberGenerator implements WinningNumberGenerator {
    private final SecureRandom random = new SecureRandom();
    public List<Integer> generate() {
        return random.ints(1, 50).distinct().limit(6).sorted().boxed().toList();
    }
}
