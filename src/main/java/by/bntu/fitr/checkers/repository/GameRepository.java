package by.bntu.fitr.checkers.repository;

import by.bntu.fitr.checkers.entity.Game;
import org.springframework.data.jpa.repository.JpaRepository;

/** Предоставляет загрузку и запись состояния партии через Spring Data JPA. */
public interface GameRepository extends JpaRepository<Game, Long> {}
