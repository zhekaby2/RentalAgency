package dao.impl;

import dao.OwnerDao;
import db.DatabaseConnection;
import model.Owner;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class JdbcOwnerDao implements OwnerDao {

    @Override
    public void create(Owner owner) {
        String sql = "INSERT INTO owners (full_name, phone) VALUES (?, ?)";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, owner.getFullName());
            pstmt.setString(2, owner.getPhone());
            pstmt.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Ошибка при создании хозяина", e);
        }
    }

    @Override
    public Owner findById(int id) {
        String sql = "SELECT * FROM owners WHERE id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, id);
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    return mapResultSetToOwner(rs);
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Ошибка при поиске хозяина", e);
        }
        return null;
    }

    @Override
    public List<Owner> findAll() {
        List<Owner> owners = new ArrayList<>();
        String sql = "SELECT * FROM owners ORDER BY full_name";
        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                owners.add(mapResultSetToOwner(rs));
            }
        } catch (SQLException e) {
            throw new RuntimeException("Ошибка при получении списка хозяев", e);
        }
        return owners;
    }

    @Override
    public void update(Owner owner) {
        String sql = "UPDATE owners SET full_name = ?, phone = ? WHERE id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, owner.getFullName());
            pstmt.setString(2, owner.getPhone());
            pstmt.setInt(3, owner.getId());
            pstmt.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Ошибка при обновлении хозяина", e);
        }
    }

    @Override
    public void delete(int id) {
        String sql = "DELETE FROM owners WHERE id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, id);
            pstmt.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Ошибка при удалении хозяина", e);
        }
    }

    // Вспомогательный метод для маппинга (преобразования строки БД в объект Java)
    private Owner mapResultSetToOwner(ResultSet rs) throws SQLException {
        return new Owner(
                rs.getInt("id"),
                rs.getString("full_name"),
                rs.getString("phone")
        );
    }
}