package com.example.digital_queue.repository;

import com.example.digital_queue.entity.Queue;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface QueueRepository extends CrudRepository<Queue, Long> {
    Optional<Queue> findByIdAndIsActiveTrue(Long id);
    @Query("""
            SELECT q FROM Queue q
            JOIN FETCH q.owner
            WHERE q.isActive = true
              AND (:titlePattern IS NULL OR LOWER(q.title) LIKE :titlePattern)
              AND (:ownerId IS NULL OR q.owner.id = :ownerId)
              AND (:isClosed IS NULL OR q.isClosed = :isClosed)
            ORDER BY q.id ASC
            """)
    List<Queue> findByFilters(
            @Param("titlePattern") String titlePattern,
            @Param("ownerId") Long ownerId,
            @Param("isClosed") Boolean isClosed
    );
}