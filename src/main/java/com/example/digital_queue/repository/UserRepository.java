package com.example.digital_queue.repository;

import com.example.digital_queue.entity.User;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface UserRepository extends CrudRepository<User, Long> {
    Optional<User> findByIdAndIsActiveTrue(Long id);
    List<User> findAllByIsActiveTrueOrderByIdAsc();
    @Query(name = "User.findActiveByNameContaining")
    List<User> searchActiveByName(@Param("namePart") String namePart);
}