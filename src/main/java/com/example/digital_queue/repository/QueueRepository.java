package com.example.digital_queue.repository;

import com.example.digital_queue.entity.Queue;

import java.util.List;

public interface QueueRepository {
    Long create(Queue queue);
    Queue findById(Long id);
    void update(Queue queue);
    void deleteById(Long id);
    List<Queue> findByFilters(String titlePart, Long ownerId, Boolean isClosed);
}