package com.example.digital_queue.entity;

import jakarta.persistence.*;

import java.time.OffsetDateTime;
import java.util.Objects;

@Entity
@Table(name = "queue_places")
@NamedQuery(
        name = "QueuePlace.findAllByQueueIdOrdered",
        query = "SELECT qp FROM QueuePlace qp JOIN FETCH qp.user WHERE qp.queue.id = :queueId ORDER BY qp.position ASC"
)
public class QueuePlace {

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "queue_places_id_seq")
    @SequenceGenerator(name = "queue_places_id_seq", sequenceName = "queue_places_id_seq", allocationSize = 1)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "queue_id", nullable = false)
    private Queue queue;

    @Column(name = "position", nullable = false)
    private int position;

    @Column(name = "created_at", nullable = false, updatable = false)
    private OffsetDateTime createdAt;

    protected QueuePlace() {}

    public QueuePlace(int position, User user, Queue queue) {
        this.position = position;
        this.user = user;
        this.queue = queue;
        this.createdAt = OffsetDateTime.now().withNano(0);
    }

    public Long getId() {
        return id;
    }
    public void setId(Long id) {
        this.id = id;
    }
    public User getUser() {
        return user;
    }
    public void setUser(User user) {
        this.user = user;
    }
    public Queue getQueue() {
        return queue;
    }
    public void setQueue(Queue queue) {
        this.queue = queue;
    }
    public int getPosition() {
        return position;
    }
    public void setPosition(int position) {
        this.position = position;
    }
    public OffsetDateTime getCreatedAt() {
        return createdAt;
    }
    public void setCreatedAt(OffsetDateTime createdAt) {
        this.createdAt = createdAt;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof QueuePlace that)) return false;
        return id != null && Objects.equals(id, that.id);
    }

    @Override
    public int hashCode() {
        return getClass().hashCode();
    }
}