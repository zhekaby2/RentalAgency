package dao.impl;

import dao.OwnerDao;
import db.DatabaseConnection;
import exception.DatabaseException;
import model.Owner;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class JdbcOwnerDao implements OwnerDao {
    private static final String INSERT_OWNER_SQL = "INSERT INTO owners (full_name, phone) VALUES (?, ?)";
    private static final String SELECT_OWNER_BY_ID_SQL = "SELECT id, full_name, phone FROM owners WHERE id = ?";
    private static final String SELECT_ALL_OWNERS_SQL = "SELECT id, full_name, phone FROM owners ORDER BY full_name";
    private static final String UPDATE_OWNER_SQL = "UPDATE owners SET full_name = ?, phone = ? WHERE id = ?";
    private static final String DELETE_OWNER_SQL = "DELETE FROM owners WHERE id = ?";

    @Override
    public void create(Owner owner) {
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(INSERT_OWNER_SQL)) {
            statement.setString(1, owner.getFullName());
            statement.setString(2, owner.getPhone());
            statement.executeUpdate();
        } catch (SQLException exception) {
            throw new DatabaseException("Failed to create owner", exception);
        }
    }

    @Override
    public Optional<Owner> findById(int id) {
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(SELECT_OWNER_BY_ID_SQL)) {
            statement.setInt(1, id);
            try (ResultSet resultSet = statement.executeQuery()) {
                if (resultSet.next()) {
                    return Optional.of(mapResultSetToOwner(resultSet));
                }
            }
        } catch (SQLException exception) {
            throw new DatabaseException("Failed to find owner by id", exception);
        }
        return Optional.empty();
    }

    @Override
    public List<Owner> findAll() {
        List<Owner> owners = new ArrayList<>();
        try (Connection connection = DatabaseConnection.getConnection();
             Statement statement = connection.createStatement();
             ResultSet resultSet = statement.executeQuery(SELECT_ALL_OWNERS_SQL)) {
            while (resultSet.next()) {
                owners.add(mapResultSetToOwner(resultSet));
            }
        } catch (SQLException exception) {
            throw new DatabaseException("Failed to retrieve all owners", exception);
        }
        return owners;
    }

    @Override
    public void update(Owner owner) {
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(UPDATE_OWNER_SQL)) {
            statement.setString(1, owner.getFullName());
            statement.setString(2, owner.getPhone());
            statement.setInt(3, owner.getId());
            statement.executeUpdate();
        } catch (SQLException exception) {
            throw new DatabaseException("Failed to update owner", exception);
        }
    }

    @Override
    public void delete(int id) {
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(DELETE_OWNER_SQL)) {
            statement.setInt(1, id);
            statement.executeUpdate();
        } catch (SQLException exception) {
            throw new DatabaseException("Failed to delete owner", exception);
        }
    }

    private Owner mapResultSetToOwner(ResultSet resultSet) throws SQLException {
        Owner owner = new Owner();
        owner.setId(resultSet.getInt("id"));
        owner.setFullName(resultSet.getString("full_name"));
        owner.setPhone(resultSet.getString("phone"));
        return owner;
    }
}