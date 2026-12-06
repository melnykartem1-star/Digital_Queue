package com.example.digital_queue.repository.jdbc_client;

import com.example.digital_queue.entity.Queue;
import com.example.digital_queue.repository.QueueRepository;
import org.springframework.context.annotation.Profile;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Repository;

import java.sql.Timestamp;
import java.util.List;
import java.util.Objects;

@Repository
@Profile("jdbc-client")
public class JdbcClientQueueRepository implements QueueRepository {

    private final JdbcClient jdbcClient;

    private static final RowMapper<Queue> QUEUE_ROW_MAPPER = (rs, _) -> {
        Queue queue = new Queue(rs.getString("title"));
        queue.setId(rs.getLong("id"));
        queue.setOwnerId(rs.getLong("owner_id"));
        Timestamp ts = rs.getTimestamp("created_at");
        if (ts != null) {
            queue.setCreatedAt(ts.toLocalDateTime());
        }
        queue.setActive(rs.getBoolean("is_active"));
        queue.setClosed(rs.getBoolean("is_closed"));
        return queue;
    };

    public JdbcClientQueueRepository(JdbcClient jdbcClient) {
        this.jdbcClient = jdbcClient;
    }

    @Override
    public Long create(Queue queue) {
        String sql = """
                INSERT INTO queues (owner_id, title, created_at, is_active, is_closed)
                VALUES (:ownerId, :title, :createdAt, :isActive, :isClosed)
                """;
        KeyHolder keyHolder = new GeneratedKeyHolder();

        jdbcClient.sql(sql)
                .param("ownerId", queue.getOwnerId())
                .param("title", queue.getTitle())
                .param("createdAt", Timestamp.valueOf(queue.getCreatedAt()))
                .param("isActive", queue.isActive())
                .param("isClosed", queue.isClosed())
                .update(keyHolder, "id");

        Long generatedId = Objects.requireNonNull(keyHolder.getKey()).longValue();
        queue.setId(generatedId);
        return generatedId;
    }

    @Override
    public Queue findById(Long id) {
        String sql = "SELECT id, owner_id, title, created_at, is_active, is_closed FROM queues WHERE id = :id AND is_active = TRUE";
        return jdbcClient.sql(sql)
                .param("id", id)
                .query(QUEUE_ROW_MAPPER)
                .optional()
                .orElse(null);
    }

    @Override
    public void update(Queue queue) {
        String sql = "UPDATE queues SET title = :title, is_closed = :isClosed, is_active = :isActive WHERE id = :id";
        jdbcClient.sql(sql)
                .param("title", queue.getTitle())
                .param("isClosed", queue.isClosed())
                .param("isActive", queue.isActive())
                .param("id", queue.getId())
                .update();
    }

    @Override
    public void deleteById(Long id) {
        String sql = "UPDATE queues SET is_active = FALSE WHERE id = :id";
        jdbcClient.sql(sql)
                .param("id", id)
                .update();
    }

    @Override
    public List<Queue> findByFilters(String titlePart, Long ownerId, Boolean isClosed) {
        String sql = """
                SELECT id, owner_id, title, created_at, is_active, is_closed
                FROM queues
                WHERE is_active = TRUE
                  AND (:titlePattern IS NULL OR LOWER(title) LIKE LOWER(:titlePattern))
                  AND (:ownerId IS NULL OR owner_id = :ownerId)
                  AND (:isClosed IS NULL OR is_closed = :isClosed)
                ORDER BY id
                """;
        String pattern = (titlePart == null || titlePart.isBlank()) ? null : "%" + titlePart.trim() + "%";

        return jdbcClient.sql(sql)
                .param("titlePattern", pattern)
                .param("ownerId", ownerId)
                .param("isClosed", isClosed)
                .query(QUEUE_ROW_MAPPER)
                .list();
    }
}
