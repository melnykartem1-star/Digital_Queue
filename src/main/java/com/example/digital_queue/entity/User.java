package com.example.digital_queue.entity;

import java.time.LocalDateTime;
import java.util.Objects;

public class User {

    private Long id;
    private String name;
    private LocalDateTime createdAt;
    private boolean isActive;

    public User(String name) {
        this.name = name;
        this.createdAt = LocalDateTime.now().withNano(0);
        this.isActive = true;
    }

    public Long getId() {
        return id;
    }

    public String getName() {return name;}

    public LocalDateTime getCreatedAt() {return createdAt;}

    public boolean isActive() {
        return isActive;
    }

    public void setActive(boolean active) {
        isActive = active;
    }

    public void setName(String name) {this.name = name;}

    public void setId(Long id) {
        this.id = id;
    }

    public void setCreatedAt(LocalDateTime createdAt) {this.createdAt = createdAt;}

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof User user)) return false;
        return id != null && Objects.equals(id, user.id);
    }

    @Override
    public int hashCode() {
        return getClass().hashCode();
    }
}
