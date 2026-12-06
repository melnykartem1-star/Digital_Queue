package com.example.digital_queue.repository.jdbc_client;

import com.example.digital_queue.entity.QueuePlace;
import com.example.digital_queue.repository.QueuePlaceRepository;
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
public class JdbcClientQueuePlaceRepository implements QueuePlaceRepository {

    private final JdbcClient jdbcClient;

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

    public JdbcClientQueuePlaceRepository(JdbcClient jdbcClient) {
        this.jdbcClient = jdbcClient;
    }

    @Override
    public Long create(QueuePlace queuePlace) {
        String sql = """
                INSERT INTO queue_places (queue_id, user_id, position, created_at)
                VALUES (:queueId, :userId, :position, :createdAt)
                """;
        KeyHolder keyHolder = new GeneratedKeyHolder();

        jdbcClient.sql(sql)
                .param("queueId", queuePlace.getQueueId())
                .param("userId", queuePlace.getUserId())
                .param("position", queuePlace.getPosition())
                .param("createdAt", Timestamp.valueOf(queuePlace.getCreatedAt()))
                .update(keyHolder, "id");

        Long generatedId = Objects.requireNonNull(keyHolder.getKey()).longValue();
        queuePlace.setId(generatedId);
        return generatedId;
    }

    @Override
    public QueuePlace findById(Long id) {
        String sql = "SELECT id, queue_id, user_id, position, created_at FROM queue_places WHERE id = :id";
        return jdbcClient.sql(sql)
                .param("id", id)
                .query(PLACE_ROW_MAPPER)
                .optional()
                .orElse(null);
    }

    @Override
    public void update(QueuePlace queuePlace) {
        String sql = "UPDATE queue_places SET position = :position WHERE id = :id";
        jdbcClient.sql(sql)
                .param("position", queuePlace.getPosition())
                .param("id", queuePlace.getId())
                .update();
    }

    @Override
    public void deleteById(Long id) {
        jdbcClient.sql("DELETE FROM queue_places WHERE id = :id")
                .param("id", id)
                .update();
    }

    @Override
    public void deleteAllByQueueId(Long queueId) {
        jdbcClient.sql("DELETE FROM queue_places WHERE queue_id = :queueId")
                .param("queueId", queueId)
                .update();
    }

    @Override
    public void deleteAllByUserId(Long userId) {
        jdbcClient.sql("DELETE FROM queue_places WHERE user_id = :userId")
                .param("userId", userId)
                .update();
    }

    @Override
    public List<QueuePlace> findAllByQueueId(Long queueId) {
        String sql = "SELECT id, queue_id, user_id, position, created_at FROM queue_places WHERE queue_id = :queueId ORDER BY position";
        return jdbcClient.sql(sql)
                .param("queueId", queueId)
                .query(PLACE_ROW_MAPPER)
                .list();
    }

    @Override
    public QueuePlace findByQueueIdAndUserId(Long queueId, Long userId) {
        String sql = "SELECT id, queue_id, user_id, position, created_at FROM queue_places WHERE queue_id = :queueId AND user_id = :userId";
        return jdbcClient.sql(sql)
                .param("queueId", queueId)
                .param("userId", userId)
                .query(PLACE_ROW_MAPPER)
                .optional()
                .orElse(null);
    }
}
