package com.example.digital_queue.mapper;

import com.example.digital_queue.dto.queue.QueueRequest;
import com.example.digital_queue.dto.queue.QueueResponse;
import com.example.digital_queue.entity.Queue;
import com.example.digital_queue.entity.User;
import org.springframework.stereotype.Component;

@Component
public class QueueMapper {

    public Queue toEntity(QueueRequest request, User owner) {
        if (request == null) {
            return null;
        }
        Queue queue = new Queue(request.title());
        queue.setOwner(owner);
        return queue;
    }

    public QueueResponse toResponse(Queue queue, int totalParticipants) {
        if (queue == null) {
            return null;
        }
        User owner = queue.getOwner();
        Long ownerId = (owner != null) ? owner.getId() : null;
        String ownerName = (owner != null && owner.isActive()) ? owner.getName() : "Видалений користувач";

        return new QueueResponse(
                queue.getId(),
                queue.getTitle(),
                ownerId,
                ownerName,
                queue.isClosed(),
                totalParticipants
        );
    }
}