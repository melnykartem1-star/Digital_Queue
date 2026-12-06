package com.example.digital_queue.entity;

import java.time.LocalDateTime;
import java.util.Objects;

public class Queue {

    private Long id;
    private Long ownerId;
    private String title;
    private LocalDateTime createdAt;
    private boolean isActive;
    private boolean isClosed;

    public Queue(String title) {
        this.title = title;
        this.createdAt = LocalDateTime.now().withNano(0);
        this.isActive = true;
        this.isClosed = false;
    }

    public Long getId() {
        return id;
    }

    public Long getOwnerId() {return ownerId;}

    public String getTitle() {return title;}

    public LocalDateTime getCreatedAt() {return createdAt;}

    public boolean isActive() {
        return isActive;
    }

    public boolean isClosed() {
        return isClosed;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public void setActive(boolean active) {
        isActive = active;
    }

    public void setClosed(boolean closed) {
        isClosed = closed;
    }

    public void setOwnerId(Long ownerId) {this.ownerId = ownerId;}

    public void setTitle(String title) {this.title = title;}

    public void setCreatedAt(LocalDateTime createdAt) {this.createdAt = createdAt;}

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Queue queue)) return false;
        return id != null && Objects.equals(id, queue.id);
    }

    @Override
    public int hashCode() {
        return getClass().hashCode();
    }
}
