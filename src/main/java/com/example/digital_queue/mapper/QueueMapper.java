package com.example.digital_queue.mapper;

import com.example.digital_queue.dto.queue.QueueRequest;
import com.example.digital_queue.dto.queue.QueueResponse;
import com.example.digital_queue.entity.Queue;
import org.springframework.stereotype.Component;

@Component
public class QueueMapper {

    public Queue toEntity(QueueRequest request) {
        if (request == null) {
            return null;
        }
        return new Queue(request.title());
    }

    public QueueResponse toResponse(Queue queue, String ownerName, int totalParticipants) {
        if (queue == null) {
            return null;
        }
        return new QueueResponse(
                queue.getId(),
                queue.getTitle(),
                queue.getOwnerId(),
                ownerName,
                queue.isClosed(),
                totalParticipants
        );
    }

}
