package com.example.digital_queue.dto;

public record QueuePlaceResponse(
        Long id,
        Long userId,
        Long queueId,
        String userName,
        String queueTitle,
        int  position,
        int peopleAhead
        ) {
}
