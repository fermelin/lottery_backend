package ru.hackathon.lottery.domain;

import java.time.Instant;
import java.util.List;

public record Draw(Long id, DrawStatus status, List<Integer> winningNumbers, Instant createdAt, Instant completedAt) { }
