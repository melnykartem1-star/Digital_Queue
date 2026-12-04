package com.example.digital_queue.service;

import com.example.digital_queue.dto.PageResponse;
import com.example.digital_queue.dto.queue.QueueRequest;
import com.example.digital_queue.dto.queue.QueueResponse;

import java.util.List;

public interface QueueService {
    QueueResponse createQueue(Long userId, QueueRequest queueRequest);
    QueueResponse updateQueue(Long userId, Long queueId, QueueRequest queueRequest);
    QueueResponse patchQueueWithJsonPatch(Long userId, Long queueId, String patchBody);
    QueueResponse patchQueueWithMergePatch(Long userId, Long queueId, String patchBody);
    QueueResponse getQueueById(Long queueId);
    PageResponse<QueueResponse> getAllActiveQueues(String title, Long ownerId, Boolean isClosed, int page, int size, String sortBy, String direction);
    void closeQueue(Long userId, Long queueId);
    void deleteQueueById(Long userId, Long queueId);
}