package com.example.digital_queue.mapper;

import com.example.digital_queue.dto.queue_place.QueuePlaceRequest;
import com.example.digital_queue.dto.queue_place.QueuePlaceResponse;
import com.example.digital_queue.entity.QueuePlace;
import org.springframework.stereotype.Component;

@Component
public class QueuePlaceMapper {

    public QueuePlace toEntity(QueuePlaceRequest request, int position){
        if(request == null){
            return null;
        }
        return new QueuePlace(position, request.userId(), request.queueId());
    }

    public QueuePlaceResponse toResponse(QueuePlace queuePlace, String userName, String queueTitle, int peopleAhead){
        if(queuePlace == null){
            return null;
        }
        return new QueuePlaceResponse(
                queuePlace.getId(),
                queuePlace.getUserId(),
                queuePlace.getQueueId(),
                userName,
                queueTitle,
                queuePlace.getPosition(),
                peopleAhead
        );
    }

}
