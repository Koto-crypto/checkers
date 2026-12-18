package by.bntu.fitr.checkers.repository;

import by.bntu.fitr.checkers.entity.Move;
import org.springframework.data.jpa.repository.JpaRepository;

/** Записывает принятые игровые действия в журнал. */
public interface MoveRepository extends JpaRepository<Move, Long> {}
