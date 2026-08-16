package ru.hackathon.lottery.service;

import org.junit.jupiter.api.Test;
import ru.hackathon.lottery.domain.Draw;
import ru.hackathon.lottery.domain.DrawStatus;
import ru.hackathon.lottery.domain.Ticket;
import ru.hackathon.lottery.domain.TicketStatus;
import ru.hackathon.lottery.repository.DrawRepository;
import ru.hackathon.lottery.repository.TicketRepository;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class LotteryServiceTest {
    private final InMemoryDrawRepository draws = new InMemoryDrawRepository();
    private final InMemoryTicketRepository tickets = new InMemoryTicketRepository();
    private final LotteryService service = new LotteryService(draws, tickets,
            () -> List.of(1, 7, 12, 24, 35, 49));

    @Test
    void completesDrawAndMarksMatchingTicketAsWin() {
        Draw draw = draws.save(new Draw(null, DrawStatus.ACTIVE, null, Instant.now(), null));
        Ticket winner = tickets.save(new Ticket(null, draw.id(), "user-1", List.of(1, 7, 12, 24, 35, 49), TicketStatus.PENDING, Instant.now()));
        Ticket loser = tickets.save(new Ticket(null, draw.id(), "user-2", List.of(2, 8, 13, 25, 36, 48), TicketStatus.PENDING, Instant.now()));

        Draw completed = service.completeDraw(draw.id());

        assertEquals(DrawStatus.COMPLETED, completed.status());
        assertEquals(List.of(1, 7, 12, 24, 35, 49), completed.winningNumbers());
        assertEquals(TicketStatus.WIN, tickets.findById(winner.id()).orElseThrow().status());
        assertEquals(TicketStatus.LOSE, tickets.findById(loser.id()).orElseThrow().status());
    }

    @Test
    void refusesToCreateTicketForCompletedDraw() {
        Draw completed = draws.save(new Draw(null, DrawStatus.COMPLETED, List.of(1, 7, 12, 24, 35, 49), Instant.now(), Instant.now()));

        assertThrows(ConflictException.class,
                () -> service.createTicket(completed.id(), "user-1", List.of(1, 7, 12, 24, 35, 49)));
    }

    @Test
    void refusesToCompleteDrawTwice() {
        Draw completed = draws.save(new Draw(null, DrawStatus.COMPLETED, List.of(1, 7, 12, 24, 35, 49), Instant.now(), Instant.now()));

        assertThrows(ConflictException.class, () -> service.completeDraw(completed.id()));
    }

    private static final class InMemoryDrawRepository implements DrawRepository {
        private final List<Draw> values = new ArrayList<>();
        private long nextId = 1;

        @Override public Draw save(Draw draw) {
            Draw saved = new Draw(nextId++, draw.status(), draw.winningNumbers(), draw.createdAt(), draw.completedAt());
            values.add(saved);
            return saved;
        }
        @Override public Optional<Draw> findById(long id) { return values.stream().filter(value -> value.id() == id).findFirst(); }
        @Override public List<Draw> findActive() { return values.stream().filter(value -> value.status() == DrawStatus.ACTIVE).toList(); }
        @Override public Draw complete(long id, List<Integer> winningNumbers) {
            Draw current = findById(id).orElseThrow();
            values.remove(current);
            Draw completed = new Draw(id, DrawStatus.COMPLETED, winningNumbers, current.createdAt(), Instant.now());
            values.add(completed);
            return completed;
        }
    }

    private static final class InMemoryTicketRepository implements TicketRepository {
        private final List<Ticket> values = new ArrayList<>();
        private long nextId = 1;

        @Override public Ticket save(Ticket ticket) {
            Ticket saved = new Ticket(nextId++, ticket.drawId(), ticket.userId(), ticket.numbers(), ticket.status(), ticket.createdAt());
            values.add(saved);
            return saved;
        }
        @Override public Optional<Ticket> findById(long id) { return values.stream().filter(value -> value.id() == id).findFirst(); }
        @Override public void updateStatuses(long drawId, List<Integer> winningNumbers) {
            for (int i = 0; i < values.size(); i++) {
                Ticket ticket = values.get(i);
                if (ticket.drawId() == drawId && ticket.status() == TicketStatus.PENDING) {
                    TicketStatus status = ticket.numbers().equals(winningNumbers) ? TicketStatus.WIN : TicketStatus.LOSE;
                    values.set(i, new Ticket(ticket.id(), ticket.drawId(), ticket.userId(), ticket.numbers(), status, ticket.createdAt()));
                }
            }
        }
    }
}
