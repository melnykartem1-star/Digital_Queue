package com.example.digital_queue.repository;

import com.example.digital_queue.entity.QueuePlace;

import java.util.List;

public interface QueuePlaceRepository {

    QueuePlace save(QueuePlace queuePlace);
    QueuePlace findById(Long id);
    void deleteById(Long id);
    List<QueuePlace> findAllByQueueId(Long queueId);
    QueuePlace findByQueueIdAndUserId(Long queueId, Long userId);

}
