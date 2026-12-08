package dao.impl;

import dao.ContractDao;
import db.DatabaseConnection;
import exception.DatabaseException;
import model.Contract;
import model.ContractStatus;

import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class JdbcContractDao implements ContractDao {
    private static final String INSERT_CONTRACT_SQL = "INSERT INTO contracts (apartment_id, client_name, start_date, end_date, total_price, status) VALUES (?, ?, ?, ?, ?, ?)";
    private static final String SELECT_CONTRACTS_SQL = "SELECT id, apartment_id, client_name, start_date, end_date, total_price, status FROM contracts";
    private static final String SELECT_CONTRACT_BY_ID_SQL = SELECT_CONTRACTS_SQL + " WHERE id = ?";
    private static final String SELECT_ALL_CONTRACTS_SQL = SELECT_CONTRACTS_SQL + " ORDER BY id DESC";
    private static final String UPDATE_STATUS_SQL = "UPDATE contracts SET status = ? WHERE id = ?";
    private static final String DELETE_CONTRACT_SQL = "DELETE FROM contracts WHERE id = ?";
    private static final String EXISTS_BY_APARTMENT_SQL = "SELECT 1 FROM contracts WHERE apartment_id = ? LIMIT 1";
    private static final String EXISTS_ACTIVE_BY_APARTMENT_SQL = "SELECT 1 FROM contracts WHERE apartment_id = ? AND status = ? LIMIT 1";

    // Периоды [начало, конец) пересекаются, если начало каждого раньше конца другого.
    // Даты хранятся как текст ISO-8601 (yyyy-MM-dd), и сравнение строк даёт тот же порядок, что и сравнение дат.
    private static final String EXISTS_OVERLAPPING_SQL =
            "SELECT 1 FROM contracts WHERE apartment_id = ? AND status = ? AND start_date < ? AND end_date > ? LIMIT 1";

    @Override
    public void create(Contract contract) {
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(INSERT_CONTRACT_SQL)) {
            statement.setInt(1, contract.getApartmentId());
            statement.setString(2, contract.getClientName());
            statement.setString(3, contract.getStartDate().toString());
            statement.setString(4, contract.getEndDate().toString());
            statement.setBigDecimal(5, contract.getTotalPrice());
            statement.setString(6, contract.getStatus().name());
            statement.executeUpdate();
        } catch (SQLException exception) {
            throw new DatabaseException("Failed to create contract", exception);
        }
    }

    @Override
    public Optional<Contract> findById(int id) {
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(SELECT_CONTRACT_BY_ID_SQL)) {
            statement.setInt(1, id);
            try (ResultSet resultSet = statement.executeQuery()) {
                if (resultSet.next()) {
                    return Optional.of(mapResultSetToContract(resultSet));
                }
            }
        } catch (SQLException exception) {
            throw new DatabaseException("Failed to find contract by id", exception);
        }
        return Optional.empty();
    }

    @Override
    public List<Contract> findAll() {
        List<Contract> contracts = new ArrayList<>();
        try (Connection connection = DatabaseConnection.getConnection();
             Statement statement = connection.createStatement();
             ResultSet resultSet = statement.executeQuery(SELECT_ALL_CONTRACTS_SQL)) {
            while (resultSet.next()) {
                contracts.add(mapResultSetToContract(resultSet));
            }
        } catch (SQLException exception) {
            throw new DatabaseException("Failed to retrieve contracts", exception);
        }
        return contracts;
    }

    @Override
    public void updateStatus(int id, ContractStatus status) {
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(UPDATE_STATUS_SQL)) {
            statement.setString(1, status.name());
            statement.setInt(2, id);
            statement.executeUpdate();
        } catch (SQLException exception) {
            throw new DatabaseException("Failed to update contract status", exception);
        }
    }

    @Override
    public void delete(int id) {
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(DELETE_CONTRACT_SQL)) {
            statement.setInt(1, id);
            statement.executeUpdate();
        } catch (SQLException exception) {
            throw new DatabaseException("Failed to delete contract", exception);
        }
    }

    @Override
    public boolean existsByApartmentId(int apartmentId) {
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(EXISTS_BY_APARTMENT_SQL)) {
            statement.setInt(1, apartmentId);
            try (ResultSet resultSet = statement.executeQuery()) {
                return resultSet.next();
            }
        } catch (SQLException exception) {
            throw new DatabaseException("Failed to check contracts of apartment", exception);
        }
    }

    @Override
    public boolean existsActiveByApartmentId(int apartmentId) {
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(EXISTS_ACTIVE_BY_APARTMENT_SQL)) {
            statement.setInt(1, apartmentId);
            statement.setString(2, ContractStatus.ACTIVE.name());
            try (ResultSet resultSet = statement.executeQuery()) {
                return resultSet.next();
            }
        } catch (SQLException exception) {
            throw new DatabaseException("Failed to check active contracts of apartment", exception);
        }
    }

    @Override
    public boolean existsOverlapping(int apartmentId, LocalDate startDate, LocalDate endDate) {
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(EXISTS_OVERLAPPING_SQL)) {
            statement.setInt(1, apartmentId);
            statement.setString(2, ContractStatus.ACTIVE.name());
            statement.setString(3, endDate.toString());   // start_date существующего < конца нового
            statement.setString(4, startDate.toString()); // end_date существующего > начала нового
            try (ResultSet resultSet = statement.executeQuery()) {
                return resultSet.next();
            }
        } catch (SQLException exception) {
            throw new DatabaseException("Failed to check overlapping contracts", exception);
        }
    }

    private Contract mapResultSetToContract(ResultSet resultSet) throws SQLException {
        Contract contract = new Contract();
        contract.setId(resultSet.getInt("id"));
        contract.setApartmentId(resultSet.getInt("apartment_id"));
        contract.setClientName(resultSet.getString("client_name"));
        contract.setStartDate(LocalDate.parse(resultSet.getString("start_date")));
        contract.setEndDate(LocalDate.parse(resultSet.getString("end_date")));
        contract.setTotalPrice(resultSet.getBigDecimal("total_price"));
        contract.setStatus(ContractStatus.valueOf(resultSet.getString("status")));
        return contract;
    }
}
