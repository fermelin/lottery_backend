package ru.hackathon.lottery.repository;

import ru.hackathon.lottery.domain.Ticket;
import java.util.List;
import java.util.Optional;

public interface TicketRepository {
    Ticket save(Ticket ticket);
    Optional<Ticket> findById(long id);
    void updateStatuses(long drawId, List<Integer> winningNumbers);
}
