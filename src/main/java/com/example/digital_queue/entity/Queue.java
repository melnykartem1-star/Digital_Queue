package com.example.digital_queue.entity;

import jakarta.persistence.*;

import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

@Entity
@Table(name = "queues")
public class Queue {

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "queues_id_seq")
    @SequenceGenerator(name = "queues_id_seq", sequenceName = "queues_id_seq", allocationSize = 1)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "owner_id", nullable = false)
    private User owner;

    @Column(name = "title", nullable = false)
    private String title;

    @Column(name = "created_at", nullable = false, updatable = false)
    private OffsetDateTime createdAt;

    @Column(name = "is_active", nullable = false)
    private boolean isActive;

    @Column(name = "is_closed", nullable = false)
    private boolean isClosed;

    @OneToMany(mappedBy = "queue", fetch = FetchType.LAZY)
    private List<QueuePlace> places = new ArrayList<>();

    protected Queue() {}

    public Queue(String title) {
        this.title = title;
        this.createdAt = OffsetDateTime.now().withNano(0);
        this.isActive = true;
        this.isClosed = false;
    }

    public Long getId() {
        return id;
    }
    public void setId(Long id) {
        this.id = id;
    }
    public User getOwner() {
        return owner;
    }
    public void setOwner(User owner) {
        this.owner = owner;
    }
    public String getTitle() {
        return title;
    }
    public void setTitle(String title) {
        this.title = title;
    }
    public OffsetDateTime getCreatedAt() {
        return createdAt;
    }
    public void setCreatedAt(OffsetDateTime createdAt) {
        this.createdAt = createdAt;
    }
    public boolean isActive() {
        return isActive;
    }
    public void setActive(boolean active) {
        isActive = active;
    }
    public boolean isClosed() {
        return isClosed;
    }
    public void setClosed(boolean closed) {
        isClosed = closed;
    }
    public List<QueuePlace> getPlaces() {
        return places;
    }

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