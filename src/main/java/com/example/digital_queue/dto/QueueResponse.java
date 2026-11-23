package com.example.digital_queue.dto;

public record QueueResponse(
        Long id,
        String title,
        Long ownerId,
        String ownerName,
        boolean isClosed,
        int totalParticipants
) {
}
