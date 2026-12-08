package dao.impl;

import dao.UserDao;
import db.DatabaseConnection;
import exception.DatabaseException;
import model.Role;
import model.User;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.Optional;

public class JdbcUserDao implements UserDao {
    private static final String INSERT_USER_SQL = "INSERT INTO users (username, password_hash, salt, role) VALUES (?, ?, ?, ?)";
    private static final String SELECT_USER_BY_USERNAME_SQL = "SELECT id, username, password_hash, salt, role FROM users WHERE username = ?";
    private static final String SELECT_ANY_USER_SQL = "SELECT 1 FROM users LIMIT 1";

    @Override
    public void create(User user) {
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(INSERT_USER_SQL)) {
            statement.setString(1, user.getUsername());
            statement.setString(2, user.getPasswordHash());
            statement.setString(3, user.getSalt());
            statement.setString(4, user.getRole().name());
            statement.executeUpdate();
        } catch (SQLException exception) {
            throw new DatabaseException("Failed to create user", exception);
        }
    }

    @Override
    public Optional<User> findByUsername(String username) {
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(SELECT_USER_BY_USERNAME_SQL)) {
            statement.setString(1, username);
            try (ResultSet resultSet = statement.executeQuery()) {
                if (resultSet.next()) {
                    return Optional.of(mapResultSetToUser(resultSet));
                }
            }
        } catch (SQLException exception) {
            throw new DatabaseException("Failed to find user by username", exception);
        }
        return Optional.empty();
    }

    @Override
    public boolean existsAny() {
        try (Connection connection = DatabaseConnection.getConnection();
             Statement statement = connection.createStatement();
             ResultSet resultSet = statement.executeQuery(SELECT_ANY_USER_SQL)) {
            return resultSet.next();
        } catch (SQLException exception) {
            throw new DatabaseException("Failed to check users", exception);
        }
    }

    private User mapResultSetToUser(ResultSet resultSet) throws SQLException {
        User user = new User();
        user.setId(resultSet.getInt("id"));
        user.setUsername(resultSet.getString("username"));
        user.setPasswordHash(resultSet.getString("password_hash"));
        user.setSalt(resultSet.getString("salt"));
        user.setRole(Role.valueOf(resultSet.getString("role")));
        return user;
    }
}
