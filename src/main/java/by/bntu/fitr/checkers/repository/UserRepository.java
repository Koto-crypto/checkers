package by.bntu.fitr.checkers.repository;

import by.bntu.fitr.checkers.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;

/** Предоставляет стандартные операции Spring Data JPA для профилей участников. */
public interface UserRepository extends JpaRepository<User, Long> {}
