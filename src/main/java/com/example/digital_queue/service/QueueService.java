package com.example.digital_queue.service;

import com.example.digital_queue.dto.QueueRequest;
import com.example.digital_queue.dto.QueueResponse;

import java.util.List;

public interface QueueService {

    QueueResponse createQueue(Long userId, QueueRequest queueRequest);
    QueueResponse updateQueue(Long userId, Long queueId, QueueRequest queueRequest);
    QueueResponse getQueueById(Long queueId);
    List<QueueResponse> getAllActiveQueues();
    void closeQueue(Long userId, Long queueId);
    void deleteQueueById(Long userId, Long queueId);

}
