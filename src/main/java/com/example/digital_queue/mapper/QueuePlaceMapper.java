package com.example.digital_queue.mapper;

import com.example.digital_queue.dto.queue_place.QueuePlaceRequest;
import com.example.digital_queue.dto.queue_place.QueuePlaceResponse;
import com.example.digital_queue.entity.Queue;
import com.example.digital_queue.entity.QueuePlace;
import com.example.digital_queue.entity.User;
import org.springframework.stereotype.Component;

@Component
public class QueuePlaceMapper {

    public QueuePlace toEntity(int position, User user, Queue queue) {
        return new QueuePlace(position, user, queue);
    }

    public QueuePlaceResponse toResponse(QueuePlace queuePlace, int peopleAhead) {
        if (queuePlace == null) {
            return null;
        }
        User user = queuePlace.getUser();
        Queue queue = queuePlace.getQueue();

        Long userId = (user != null) ? user.getId() : null;
        String userName = (user != null && user.isActive()) ? user.getName() : "Видалений користувач";
        Long queueId = (queue != null) ? queue.getId() : null;
        String queueTitle = (queue != null) ? queue.getTitle() : "";

        return new QueuePlaceResponse(
                queuePlace.getId(),
                userId,
                queueId,
                userName,
                queueTitle,
                queuePlace.getPosition(),
                peopleAhead
        );
    }
}