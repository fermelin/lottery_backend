package ru.hackathon.lottery.service;

import ru.hackathon.lottery.domain.*;
import ru.hackathon.lottery.repository.DrawRepository;
import ru.hackathon.lottery.repository.TicketRepository;
import java.time.Instant;
import java.util.List;

public class LotteryService {
    private final DrawRepository draws;
    private final TicketRepository tickets;
    private final WinningNumberGenerator generator;
    private final TransactionRunner transaction;

    public LotteryService(DrawRepository draws, TicketRepository tickets, WinningNumberGenerator generator) {
        this(draws, tickets, generator, new TransactionRunner() {
            @Override public <T> T run(java.util.function.Supplier<T> action) { return action.get(); }
        });
    }
    public LotteryService(DrawRepository draws, TicketRepository tickets, WinningNumberGenerator generator, TransactionRunner transaction) {
        this.draws = draws; this.tickets = tickets; this.generator = generator; this.transaction = transaction;
    }
    public Draw createDraw() { return draws.save(new Draw(null, DrawStatus.ACTIVE, null, Instant.now(), null)); }
    public List<Draw> getActiveDraws() { return draws.findActive(); }
    public Ticket createTicket(long drawId, String userId, List<Integer> numbers) {
        if (userId == null || userId.isBlank()) throw new ValidationException("userId must not be blank");
        Draw draw = getDraw(drawId);
        if (draw.status() != DrawStatus.ACTIVE) throw new ConflictException("Draw is already completed");
        return tickets.save(new Ticket(null, drawId, userId.trim(), CombinationValidator.normalize(numbers), TicketStatus.PENDING, Instant.now()));
    }
    public Draw completeDraw(long drawId) {
        return transaction.run(() -> {
            Draw draw = getDraw(drawId);
            if (draw.status() != DrawStatus.ACTIVE) throw new ConflictException("Draw is already completed");
            List<Integer> winning = CombinationValidator.normalize(generator.generate());
            Draw completed = draws.complete(drawId, winning);
            tickets.updateStatuses(drawId, winning);
            return completed;
        });
    }
    public Ticket getTicket(long id) { return tickets.findById(id).orElseThrow(() -> new NotFoundException("Ticket not found")); }
    private Draw getDraw(long id) { return draws.findById(id).orElseThrow(() -> new NotFoundException("Draw not found")); }
}
