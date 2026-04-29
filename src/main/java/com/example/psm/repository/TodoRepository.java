package com.example.psm.repository;

import com.example.psm.domain.Todo;
import com.example.psm.domain.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface TodoRepository extends JpaRepository<Todo, Long> {

    List<Todo> findByUser(User user);

    Optional<Todo> findByIdAndUser(Long id, User user);

    @Query("SELECT t FROM Todo t WHERE t.user = :user AND " +
           "(:keyword IS NULL OR LOWER(t.title) LIKE LOWER(CONCAT('%', :keyword, '%')) OR LOWER(t.content) LIKE LOWER(CONCAT('%', :keyword, '%'))) AND " +
           "(:dueDate IS NULL OR t.dueDate = :dueDate)")
    List<Todo> search(@Param("user") User user, @Param("keyword") String keyword, @Param("dueDate") LocalDate dueDate);
}
