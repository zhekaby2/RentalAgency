package dao.impl;

import dao.ApartmentDao;
import db.DatabaseConnection;
import dto.ApartmentFilter;
import exception.DatabaseException;
import model.Apartment;
import model.ApartmentStatus;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Optional;

public class JdbcApartmentDao implements ApartmentDao {
    private static final String INSERT_APARTMENT_SQL = "INSERT INTO apartments (owner_id, address, rooms, price_per_day, price_per_month, status) VALUES (?, ?, ?, ?, ?, ?)";
    private static final String SELECT_APARTMENTS_SQL = "SELECT id, owner_id, address, rooms, price_per_day, price_per_month, status FROM apartments";
    private static final String SELECT_APARTMENT_BY_ID_SQL = SELECT_APARTMENTS_SQL + " WHERE id = ?";
    private static final String UPDATE_APARTMENT_SQL = "UPDATE apartments SET owner_id = ?, address = ?, rooms = ?, price_per_day = ?, price_per_month = ?, status = ? WHERE id = ?";
    private static final String DELETE_APARTMENT_SQL = "DELETE FROM apartments WHERE id = ?";
    private static final String EXISTS_BY_OWNER_SQL = "SELECT 1 FROM apartments WHERE owner_id = ? LIMIT 1";

    // Поиск по части адреса без учёта регистра. ESCAPE нужен, чтобы символы % и _ из запроса не работали как шаблон
    private static final String ADDRESS_LIKE_CONDITION = DatabaseConnection.LOWER_FUNCTION + "(address) LIKE ? ESCAPE '\\'";

    @Override
    public void create(Apartment apartment) {
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(INSERT_APARTMENT_SQL)) {
            statement.setInt(1, apartment.getOwnerId());
            statement.setString(2, apartment.getAddress());
            statement.setInt(3, apartment.getRooms());
            statement.setBigDecimal(4, apartment.getPricePerDay());
            statement.setBigDecimal(5, apartment.getPricePerMonth());
            statement.setString(6, apartment.getStatus().name());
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

    /**
     * Поиск с фильтрами и сортировкой целиком на стороне SQL.
     * Текст запроса собирается из готовых кусков с "?", а сами значения передаются отдельно через PreparedStatement,
     * поэтому внедрить SQL через значения фильтров нельзя.
     */
    @Override
    public List<Apartment> search(ApartmentFilter filter) {
        List<String> conditions = new ArrayList<>();
        List<Object> parameters = new ArrayList<>();

        if (filter.status() != null) {
            conditions.add("status = ?");
            parameters.add(filter.status().name());
        }
        if (filter.rooms() != null) {
            conditions.add("rooms = ?");
            parameters.add(filter.rooms());
        }
        if (filter.minPrice() != null) {
            conditions.add("price_per_day >= ?");
            parameters.add(filter.minPrice());
        }
        if (filter.maxPrice() != null) {
            conditions.add("price_per_day <= ?");
            parameters.add(filter.maxPrice());
        }
        if (filter.address() != null && !filter.address().isBlank()) {
            conditions.add(ADDRESS_LIKE_CONDITION);
            parameters.add("%" + escapeLike(filter.address().trim().toLowerCase(Locale.ROOT)) + "%");
        }

        StringBuilder sql = new StringBuilder(SELECT_APARTMENTS_SQL);
        if (!conditions.isEmpty()) {
            sql.append(" WHERE ").append(String.join(" AND ", conditions));
        }
        // Сортировка берётся из enum (белый список), второй ключ id делает порядок стабильным
        sql.append(" ORDER BY ").append(filter.sort().getOrderBy()).append(", id ASC");

        List<Apartment> apartments = new ArrayList<>();
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql.toString())) {
            for (int i = 0; i < parameters.size(); i++) {
                statement.setObject(i + 1, parameters.get(i));
            }
            try (ResultSet resultSet = statement.executeQuery()) {
                while (resultSet.next()) {
                    apartments.add(mapResultSetToApartment(resultSet));
                }
            }
        } catch (SQLException exception) {
            throw new DatabaseException("Failed to search apartments", exception);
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
            statement.setBigDecimal(5, apartment.getPricePerMonth());
            statement.setString(6, apartment.getStatus().name());
            statement.setInt(7, apartment.getId());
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

    @Override
    public boolean existsByOwnerId(int ownerId) {
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(EXISTS_BY_OWNER_SQL)) {
            statement.setInt(1, ownerId);
            try (ResultSet resultSet = statement.executeQuery()) {
                return resultSet.next();
            }
        } catch (SQLException exception) {
            throw new DatabaseException("Failed to check apartments of owner", exception);
        }
    }

    // Экранирует служебные символы шаблона LIKE обратной косой чертой (она же указана в ESCAPE)
    private String escapeLike(String text) {
        return text.replace("\\", "\\\\").replace("%", "\\%").replace("_", "\\_");
    }

    private Apartment mapResultSetToApartment(ResultSet resultSet) throws SQLException {
        Apartment apartment = new Apartment();
        apartment.setId(resultSet.getInt("id"));
        apartment.setOwnerId(resultSet.getInt("owner_id"));
        apartment.setAddress(resultSet.getString("address"));
        apartment.setRooms(resultSet.getInt("rooms"));
        apartment.setPricePerDay(resultSet.getBigDecimal("price_per_day"));
        apartment.setPricePerMonth(resultSet.getBigDecimal("price_per_month"));
        apartment.setStatus(ApartmentStatus.valueOf(resultSet.getString("status")));
        return apartment;
    }
}
