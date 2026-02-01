package com.syos.infrastructure.repository.jdbc;

import com.syos.domain.model.User;
import com.syos.domain.repository.UserRepository;
import com.syos.infrastructure.config.DatabaseManager;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Optional;

public class JdbcUserRepository implements UserRepository {
    private final DatabaseManager databaseManager;

    public JdbcUserRepository(DatabaseManager databaseManager) {
        if (databaseManager == null) throw new IllegalArgumentException("Database manager cannot be null");
        this.databaseManager = databaseManager;
    }

    @Override
    public void save(User user) {
        if (user == null) throw new IllegalArgumentException("User cannot be null");
        String sql = "INSERT INTO users (user_id, username, email) VALUES (?, ?, ?) " +
                "ON DUPLICATE KEY UPDATE username = VALUES(username), email = VALUES(email)";
        try (Connection connection = databaseManager.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, user.getUserId());
            statement.setString(2, user.getUsername());
            statement.setString(3, user.getEmail());
            statement.executeUpdate();
        } catch (SQLException ex) {
            throw new IllegalStateException("Failed to save user", ex);
        }
    }

    @Override
    public Optional<User> findById(String userId) {
        if (userId == null) throw new IllegalArgumentException("User ID cannot be null");
        String sql = "SELECT user_id, username, email FROM users WHERE user_id = ?";
        try (Connection connection = databaseManager.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, userId);
            try (ResultSet resultSet = statement.executeQuery()) {
                if (resultSet.next()) {
                    return Optional.of(mapUser(resultSet));
                }
                return Optional.empty();
            }
        } catch (SQLException ex) {
            throw new IllegalStateException("Failed to load user", ex);
        }
    }

    @Override
    public boolean exists(String userId) {
        if (userId == null) throw new IllegalArgumentException("User ID cannot be null");
        String sql = "SELECT 1 FROM users WHERE user_id = ?";
        try (Connection connection = databaseManager.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, userId);
            try (ResultSet resultSet = statement.executeQuery()) {
                return resultSet.next();
            }
        } catch (SQLException ex) {
            throw new IllegalStateException("Failed to check user existence", ex);
        }
    }

    @Override
    public synchronized String nextUserId() {
        String sql = "SELECT user_id FROM users WHERE user_id LIKE 'USER-%' ORDER BY user_id DESC LIMIT 1";
        try (Connection connection = databaseManager.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet resultSet = statement.executeQuery()) {
            if (resultSet.next()) {
                String lastId = resultSet.getString("user_id");
                int nextValue = parseNextIdValue(lastId);
                return String.format("USER-%06d", nextValue);
            }
        } catch (SQLException ex) {
            throw new IllegalStateException("Failed to generate next user id", ex);
        }
        return "USER-000001";
    }

    private User mapUser(ResultSet resultSet) throws SQLException {
        String userId = resultSet.getString("user_id");
        String username = resultSet.getString("username");
        String email = resultSet.getString("email");
        return new User(userId, username, email);
    }

    private int parseNextIdValue(String userId) {
        if (userId == null || !userId.startsWith("USER-")) {
            return 1;
        }
        try {
            int current = Integer.parseInt(userId.substring("USER-".length()));
            return current + 1;
        } catch (NumberFormatException ex) {
            return 1;
        }
    }
}
