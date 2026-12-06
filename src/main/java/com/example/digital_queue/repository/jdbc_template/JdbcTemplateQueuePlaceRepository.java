package com.example.digital_queue.repository.jdbc_template;

import com.example.digital_queue.entity.QueuePlace;
import com.example.digital_queue.repository.QueuePlaceRepository;
import org.springframework.context.annotation.Profile;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Repository;

import java.sql.PreparedStatement;
import java.sql.Timestamp;
import java.util.List;
import java.util.Objects;

@Repository
@Profile("jdbc-template")
public class JdbcTemplateQueuePlaceRepository implements QueuePlaceRepository {

    private final JdbcTemplate jdbcTemplate;

    private static final RowMapper<QueuePlace> PLACE_ROW_MAPPER = (rs, _) -> {
        QueuePlace place = new QueuePlace(
                rs.getInt("position"),
                rs.getLong("user_id"),
                rs.getLong("queue_id")
        );
        place.setId(rs.getLong("id"));
        Timestamp ts = rs.getTimestamp("created_at");
        if (ts != null) {
            place.setCreatedAt(ts.toLocalDateTime());
        }
        return place;
    };

    public JdbcTemplateQueuePlaceRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @Override
    public Long create(QueuePlace queuePlace) {
        String sql = "INSERT INTO queue_places (queue_id, user_id, position, created_at) VALUES (?, ?, ?, ?)";
        KeyHolder keyHolder = new GeneratedKeyHolder();

        jdbcTemplate.update(connection -> {
            PreparedStatement ps = connection.prepareStatement(sql, new String[]{"id"});
            ps.setLong(1, queuePlace.getQueueId());
            ps.setLong(2, queuePlace.getUserId());
            ps.setInt(3, queuePlace.getPosition());
            ps.setTimestamp(4, Timestamp.valueOf(queuePlace.getCreatedAt()));
            return ps;
        }, keyHolder);

        Long generatedId = Objects.requireNonNull(keyHolder.getKey()).longValue();
        queuePlace.setId(generatedId);
        return generatedId;
    }

    @Override
    public QueuePlace findById(Long id) {
        String sql = "SELECT id, queue_id, user_id, position, created_at FROM queue_places WHERE id = ?";
        List<QueuePlace> list = jdbcTemplate.query(sql, PLACE_ROW_MAPPER, id);
        return list.isEmpty() ? null : list.getFirst();
    }

    @Override
    public void update(QueuePlace queuePlace) {
        String sql = "UPDATE queue_places SET position = ? WHERE id = ?";
        jdbcTemplate.update(sql, queuePlace.getPosition(), queuePlace.getId());
    }

    @Override
    public void deleteById(Long id) {
        jdbcTemplate.update("DELETE FROM queue_places WHERE id = ?", id);
    }

    @Override
    public void deleteAllByQueueId(Long queueId) {
        jdbcTemplate.update("DELETE FROM queue_places WHERE queue_id = ?", queueId);
    }

    @Override
    public void deleteAllByUserId(Long userId) {
        jdbcTemplate.update("DELETE FROM queue_places WHERE user_id = ?", userId);
    }

    @Override
    public List<QueuePlace> findAllByQueueId(Long queueId) {
        String sql = "SELECT id, queue_id, user_id, position, created_at FROM queue_places WHERE queue_id = ? ORDER BY position";
        return jdbcTemplate.query(sql, PLACE_ROW_MAPPER, queueId);
    }

    @Override
    public QueuePlace findByQueueIdAndUserId(Long queueId, Long userId) {
        String sql = "SELECT id, queue_id, user_id, position, created_at FROM queue_places WHERE queue_id = ? AND user_id = ?";
        List<QueuePlace> list = jdbcTemplate.query(sql, PLACE_ROW_MAPPER, queueId, userId);
        return list.isEmpty() ? null : list.getFirst();
    }
}
