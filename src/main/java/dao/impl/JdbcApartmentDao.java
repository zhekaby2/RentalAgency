package dao.impl;

import dao.ApartmentDao;
import db.DatabaseConnection;
import exception.DatabaseException;
import model.Apartment;
import model.ApartmentStatus;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class JdbcApartmentDao implements ApartmentDao {
    private static final String INSERT_APARTMENT_SQL = "INSERT INTO apartments (owner_id, address, rooms, price_per_day, status) VALUES (?, ?, ?, ?, ?)";
    private static final String SELECT_APARTMENT_BY_ID_SQL = "SELECT id, owner_id, address, rooms, price_per_day, status FROM apartments WHERE id = ?";
    private static final String SELECT_ALL_APARTMENTS_SQL = "SELECT id, owner_id, address, rooms, price_per_day, status FROM apartments ORDER BY address";
    private static final String UPDATE_APARTMENT_SQL = "UPDATE apartments SET owner_id = ?, address = ?, rooms = ?, price_per_day = ?, status = ? WHERE id = ?";
    private static final String DELETE_APARTMENT_SQL = "DELETE FROM apartments WHERE id = ?";

    @Override
    public void create(Apartment apartment) {
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(INSERT_APARTMENT_SQL)) {
            statement.setInt(1, apartment.getOwnerId());
            statement.setString(2, apartment.getAddress());
            statement.setInt(3, apartment.getRooms());
            statement.setBigDecimal(4, apartment.getPricePerDay());
            statement.setString(5, apartment.getStatus().name());
            statement.executeUpdate();
        } catch (SQLException exception) {
            throw new DatabaseException("Failed to create apartment", exception);
        }
    }

    @Override
    public Optional<Apartment> findById(int id) {
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(SELECT_APARTMENT_BY_ID_SQL)) {
            statement.setInt(1, id);
            try (ResultSet resultSet = statement.executeQuery()) {
                if (resultSet.next()) {
                    return Optional.of(mapResultSetToApartment(resultSet));
                }
            }
        } catch (SQLException exception) {
            throw new DatabaseException("Failed to find apartment by id", exception);
        }
        return Optional.empty();
    }

    @Override
    public List<Apartment> findAll() {
        List<Apartment> apartments = new ArrayList<>();
        try (Connection connection = DatabaseConnection.getConnection();
             Statement statement = connection.createStatement();
             ResultSet resultSet = statement.executeQuery(SELECT_ALL_APARTMENTS_SQL)) {
            while (resultSet.next()) {
                apartments.add(mapResultSetToApartment(resultSet));
            }
        } catch (SQLException exception) {
            throw new DatabaseException("Failed to retrieve all apartments", exception);
        }
        return apartments;
    }

    @Override
    public void update(Apartment apartment) {
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(UPDATE_APARTMENT_SQL)) {
            statement.setInt(1, apartment.getOwnerId());
            statement.setString(2, apartment.getAddress());
            statement.setInt(3, apartment.getRooms());
            statement.setBigDecimal(4, apartment.getPricePerDay());
            statement.setString(5, apartment.getStatus().name());
            statement.setInt(6, apartment.getId());
            statement.executeUpdate();
        } catch (SQLException exception) {
            throw new DatabaseException("Failed to update apartment", exception);
        }
    }

    @Override
    public void delete(int id) {
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(DELETE_APARTMENT_SQL)) {
            statement.setInt(1, id);
            statement.executeUpdate();
        } catch (SQLException exception) {
            throw new DatabaseException("Failed to delete apartment", exception);
        }
    }

    private Apartment mapResultSetToApartment(ResultSet resultSet) throws SQLException {
        Apartment apartment = new Apartment();
        apartment.setId(resultSet.getInt("id"));
        apartment.setOwnerId(resultSet.getInt("owner_id"));
        apartment.setAddress(resultSet.getString("address"));
        apartment.setRooms(resultSet.getInt("rooms"));
        apartment.setPricePerDay(resultSet.getBigDecimal("price_per_day"));
        apartment.setStatus(ApartmentStatus.valueOf(resultSet.getString("status")));
        return apartment;
    }
}