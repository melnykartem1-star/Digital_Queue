package com.example.digital_queue.repository.jdbc_template;

import com.example.digital_queue.entity.Queue;
import com.example.digital_queue.repository.QueueRepository;
import org.springframework.context.annotation.Profile;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Repository;

import java.sql.PreparedStatement;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

@Repository
@Profile("jdbc-template")
public class JdbcTemplateQueueRepository implements QueueRepository {

    private final JdbcTemplate jdbcTemplate;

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

    public JdbcTemplateQueueRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @Override
    public Long create(Queue queue) {
        String sql = "INSERT INTO queues (owner_id, title, created_at, is_active, is_closed) VALUES (?, ?, ?, ?, ?)";
        KeyHolder keyHolder = new GeneratedKeyHolder();

        jdbcTemplate.update(connection -> {
            PreparedStatement ps = connection.prepareStatement(sql, new String[]{"id"});
            ps.setLong(1, queue.getOwnerId());
            ps.setString(2, queue.getTitle());
            ps.setTimestamp(3, Timestamp.valueOf(queue.getCreatedAt()));
            ps.setBoolean(4, queue.isActive());
            ps.setBoolean(5, queue.isClosed());
            return ps;
        }, keyHolder);

        Long generatedId = Objects.requireNonNull(keyHolder.getKey()).longValue();
        queue.setId(generatedId);
        return generatedId;
    }

    @Override
    public Queue findById(Long id) {
        String sql = "SELECT id, owner_id, title, created_at, is_active, is_closed FROM queues WHERE id = ? AND is_active = TRUE";
        List<Queue> queues = jdbcTemplate.query(sql, QUEUE_ROW_MAPPER, id);
        return queues.isEmpty() ? null : queues.getFirst();
    }

    @Override
    public void update(Queue queue) {
        String sql = "UPDATE queues SET title = ?, is_closed = ?, is_active = ? WHERE id = ?";
        jdbcTemplate.update(sql, queue.getTitle(), queue.isClosed(), queue.isActive(), queue.getId());
    }

    @Override
    public void deleteById(Long id) {
        String sql = "UPDATE queues SET is_active = FALSE WHERE id = ?";
        jdbcTemplate.update(sql, id);
    }

    @Override
    public List<Queue> findByFilters(String titlePart, Long ownerId, Boolean isClosed) {
        StringBuilder sql = new StringBuilder(
                "SELECT id, owner_id, title, created_at, is_active, is_closed FROM queues WHERE is_active = TRUE"
        );
        List<Object> params = new ArrayList<>();

        if (titlePart != null && !titlePart.isBlank()) {
            sql.append(" AND LOWER(title) LIKE LOWER(?)");
            params.add("%" + titlePart.trim() + "%");
        }
        if (ownerId != null) {
            sql.append(" AND owner_id = ?");
            params.add(ownerId);
        }
        if (isClosed != null) {
            sql.append(" AND is_closed = ?");
            params.add(isClosed);
        }
        sql.append(" ORDER BY id");

        return jdbcTemplate.query(sql.toString(), QUEUE_ROW_MAPPER, params.toArray());
    }
}
