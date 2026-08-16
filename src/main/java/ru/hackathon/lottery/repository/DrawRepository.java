package ru.hackathon.lottery.repository;

import ru.hackathon.lottery.domain.Draw;
import java.util.List;
import java.util.Optional;

public interface DrawRepository {
    Draw save(Draw draw);
    Optional<Draw> findById(long id);
    List<Draw> findActive();
    Draw complete(long id, List<Integer> winningNumbers);
}
