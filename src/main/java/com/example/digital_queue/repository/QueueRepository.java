package com.example.digital_queue.repository;

import com.example.digital_queue.entity.Queue;

import java.util.List;

public interface QueueRepository {

    Queue save(Queue queue);
    Queue findById(Long id);
    void deleteById(Long id);
    List<Queue> findAllActive();
}
