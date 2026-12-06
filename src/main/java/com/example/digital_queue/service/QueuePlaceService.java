package com.example.digital_queue.service;

import com.example.digital_queue.dto.queue_place.QueuePlaceRequest;
import com.example.digital_queue.dto.queue_place.QueuePlaceResponse;

import java.util.List;

public interface QueuePlaceService {
    QueuePlaceResponse joinQueue(QueuePlaceRequest request);
    List<QueuePlaceResponse> joinQueueBatch(Long queueId, List<Long> userIds);
    List<QueuePlaceResponse> getAllByQueueId(Long queueId);
    QueuePlaceResponse callNext(Long ownerId, Long queueId);
    void removeFromQueue(Long actorUserId, Long queueId, Long queuePlaceId);
}
