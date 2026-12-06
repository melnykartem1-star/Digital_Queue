package com.example.digital_queue.repository.jdbc_client;

import com.example.digital_queue.entity.User;
import com.example.digital_queue.repository.UserRepository;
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
public class JdbcClientUserRepository implements UserRepository {

    private final JdbcClient jdbcClient;

    private static final RowMapper<User> USER_ROW_MAPPER = (rs, _) -> {
        User user = new User(rs.getString("name"));
        user.setId(rs.getLong("id"));
        Timestamp ts = rs.getTimestamp("created_at");
        if (ts != null) {
            user.setCreatedAt(ts.toLocalDateTime());
        }
        user.setActive(rs.getBoolean("is_active"));
        return user;
    };

    public JdbcClientUserRepository(JdbcClient jdbcClient) {
        this.jdbcClient = jdbcClient;
    }

    @Override
    public Long create(User user) {
        String sql = "INSERT INTO users (name, created_at, is_active) VALUES (:name, :createdAt, :isActive)";
        KeyHolder keyHolder = new GeneratedKeyHolder();

        jdbcClient.sql(sql)
                .param("name", user.getName())
                .param("createdAt", Timestamp.valueOf(user.getCreatedAt()))
                .param("isActive", user.isActive())
                .update(keyHolder, "id");

        Long generatedId = Objects.requireNonNull(keyHolder.getKey()).longValue();
        user.setId(generatedId);
        return generatedId;
    }

    @Override
    public User findById(Long id) {
        String sql = "SELECT id, name, created_at, is_active FROM users WHERE id = :id AND is_active = TRUE";
        return jdbcClient.sql(sql)
                .param("id", id)
                .query(USER_ROW_MAPPER)
                .optional()
                .orElse(null);
    }

    @Override
    public void update(User user) {
        String sql = "UPDATE users SET name = :name, is_active = :isActive WHERE id = :id";
        jdbcClient.sql(sql)
                .param("name", user.getName())
                .param("isActive", user.isActive())
                .param("id", user.getId())
                .update();
    }

    @Override
    public void deleteById(Long id) {
        String sql = "UPDATE users SET is_active = FALSE WHERE id = :id";
        jdbcClient.sql(sql)
                .param("id", id)
                .update();
    }

    @Override
    public List<User> findAllActive() {
        String sql = "SELECT id, name, created_at, is_active FROM users WHERE is_active = TRUE ORDER BY id";
        return jdbcClient.sql(sql)
                .query(USER_ROW_MAPPER)
                .list();
    }

    @Override
    public List<User> searchByName(String namePart) {
        String sql = "SELECT id, name, created_at, is_active FROM users WHERE is_active = TRUE AND LOWER(name) LIKE LOWER(:pattern) ORDER BY id";
        return jdbcClient.sql(sql)
                .param("pattern", "%" + namePart.trim() + "%")
                .query(USER_ROW_MAPPER)
                .list();
    }
}
