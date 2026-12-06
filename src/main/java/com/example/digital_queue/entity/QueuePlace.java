package com.example.digital_queue.entity;

import java.time.LocalDateTime;
import java.util.Objects;

public class QueuePlace {

    private Long id;
    private Long userId;
    private Long queueId;
    private int position;
    private LocalDateTime createdAt;

    public QueuePlace(int position, Long userId, Long queueId) {
        this.position = position;
        this.userId = userId;
        this.queueId = queueId;
        this.createdAt = LocalDateTime.now().withNano(0);
    }

    public Long getId() {
        return id;
    }

    public Long getUserId() {
        return userId;
    }

    public Long getQueueId() {
        return queueId;
    }

    public LocalDateTime getCreatedAt() {return createdAt;}

    public int getPosition() {return position;}

    public void setId(Long id) {
        this.id = id;
    }

    public void setUserId(Long userId) {this.userId = userId;}

    public void setCreatedAt(LocalDateTime createdAt) {this.createdAt = createdAt;}

    public void setQueueId(Long queueId) {this.queueId = queueId;}

    @Override
    public boolean equals(Object o) {
        if(this == o) return true;
        if (!(o instanceof QueuePlace that)) return false;
        return id != null && Objects.equals(id, that.id);
    }

    @Override
    public int hashCode() {
        return getClass().hashCode();
    }
}
