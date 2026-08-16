package ru.hackathon.lottery.domain;

import java.time.Instant;
import java.util.List;

public record Ticket(Long id, long drawId, String userId, List<Integer> numbers, TicketStatus status, Instant createdAt) { }
