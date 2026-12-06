package com.example.digital_queue.repository;

import com.example.digital_queue.entity.QueuePlace;

import java.util.List;

public interface QueuePlaceRepository {
    Long create(QueuePlace queuePlace);
    QueuePlace findById(Long id);
    void update(QueuePlace queuePlace);
    void deleteById(Long id);
    void deleteAllByQueueId(Long queueId);
    void deleteAllByUserId(Long userId);
    List<QueuePlace> findAllByQueueId(Long queueId);
    QueuePlace findByQueueIdAndUserId(Long queueId, Long userId);
}