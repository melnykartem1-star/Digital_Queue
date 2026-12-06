package com.example.digital_queue.repository.jdbc_template;

import com.example.digital_queue.entity.User;
import com.example.digital_queue.repository.UserRepository;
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
public class JdbcTemplateUserRepository implements UserRepository {

    private final JdbcTemplate jdbcTemplate;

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

    public JdbcTemplateUserRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @Override
    public Long create(User user) {
        String sql = "INSERT INTO users (name, created_at, is_active) VALUES (?, ?, ?)";
        KeyHolder keyHolder = new GeneratedKeyHolder();

        jdbcTemplate.update(connection -> {
            PreparedStatement ps = connection.prepareStatement(sql, new String[]{"id"});
            ps.setString(1, user.getName());
            ps.setTimestamp(2, Timestamp.valueOf(user.getCreatedAt()));
            ps.setBoolean(3, user.isActive());
            return ps;
        }, keyHolder);

        Long generatedId = Objects.requireNonNull(keyHolder.getKey()).longValue();
        user.setId(generatedId);
        return generatedId;
    }

    @Override
    public User findById(Long id) {
        String sql = "SELECT id, name, created_at, is_active FROM users WHERE id = ? AND is_active = TRUE";
        List<User> users = jdbcTemplate.query(sql, USER_ROW_MAPPER, id);
        return users.isEmpty() ? null : users.getFirst();
    }

    @Override
    public void update(User user) {
        String sql = "UPDATE users SET name = ?, is_active = ? WHERE id = ?";
        jdbcTemplate.update(sql, user.getName(), user.isActive(), user.getId());
    }

    @Override
    public void deleteById(Long id) {
        String sql = "UPDATE users SET is_active = FALSE WHERE id = ?";
        jdbcTemplate.update(sql, id);
    }

    @Override
    public List<User> findAllActive() {
        String sql = "SELECT id, name, created_at, is_active FROM users WHERE is_active = TRUE ORDER BY id";
        return jdbcTemplate.query(sql, USER_ROW_MAPPER);
    }

    @Override
    public List<User> searchByName(String namePart) {
        String sql = "SELECT id, name, created_at, is_active FROM users WHERE is_active = TRUE AND LOWER(name) LIKE LOWER(?) ORDER BY id";
        return jdbcTemplate.query(sql, USER_ROW_MAPPER, "%" + namePart.trim() + "%");
    }
}
