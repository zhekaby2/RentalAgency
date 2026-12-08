package dao.impl;

import dao.ReportDao;
import db.DatabaseConnection;
import dto.ApartmentRatingRow;
import dto.OwnerIncomeRow;
import dto.RoomsStatsRow;
import exception.DatabaseException;
import model.ContractStatus;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * Аналитические отчёты: вся группировка и подсчёт выполняются в SQL (JOIN, GROUP BY, HAVING, SUM, COUNT, AVG, MIN, MAX).
 * В Java результат только превращается в record-строки.
 */
public class JdbcReportDao implements ReportDao {
    private static final int MONEY_SCALE = 2;

    // LEFT JOIN: владелец без квартир и без договоров всё равно попадает в отчёт (с нулями).
    // Условие "c.status <> ?" стоит в ON, а не в WHERE: в WHERE оно убрало бы таких владельцев из результата.
    // SUM по пустому набору в SQL даёт NULL, поэтому COALESCE заменяет его нулём.
    // ROUND(..., 2) убирает хвосты вида 0.30000000000000004: SQLite хранит DECIMAL как дробное число.
    private static final String OWNER_INCOME_SQL = """
            SELECT o.id AS owner_id,
                   o.full_name AS owner_name,
                   COUNT(c.id) AS contracts_count,
                   COALESCE(ROUND(SUM(c.total_price), 2), 0) AS total_income
            FROM owners o
            LEFT JOIN apartments a ON a.owner_id = o.id
            LEFT JOIN contracts c ON c.apartment_id = a.id AND c.status <> ?
            GROUP BY o.id, o.full_name
            ORDER BY total_income DESC, o.full_name ASC, o.id ASC
            """;

    // Обычный JOIN: в рейтинг попадают только квартиры, у которых есть хотя бы один неотменённый договор.
    // HAVING отбирает уже сгруппированные строки (по числу договоров), WHERE этого сделать не может.
    private static final String APARTMENT_RATING_SQL = """
            SELECT a.id AS apartment_id,
                   a.address AS address,
                   a.rooms AS rooms,
                   o.full_name AS owner_name,
                   COUNT(c.id) AS contracts_count,
                   ROUND(SUM(c.total_price), 2) AS total_income
            FROM apartments a
            JOIN owners o ON o.id = a.owner_id
            JOIN contracts c ON c.apartment_id = a.id AND c.status <> ?
            GROUP BY a.id, a.address, a.rooms, o.full_name
            HAVING COUNT(c.id) >= ?
            ORDER BY contracts_count DESC, total_income DESC, a.id ASC
            """;

    private static final String ROOMS_STATS_SQL = """
            SELECT rooms AS rooms,
                   COUNT(*) AS apartments_count,
                   ROUND(AVG(price_per_day), 2) AS avg_price_per_day,
                   MIN(price_per_day) AS min_price_per_day,
                   MAX(price_per_day) AS max_price_per_day
            FROM apartments
            GROUP BY rooms
            ORDER BY rooms ASC
            """;

    @Override
    public List<OwnerIncomeRow> findOwnerIncome() {
        List<OwnerIncomeRow> rows = new ArrayList<>();
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(OWNER_INCOME_SQL)) {
            statement.setString(1, ContractStatus.CANCELLED.name());
            try (ResultSet resultSet = statement.executeQuery()) {
                while (resultSet.next()) {
                    rows.add(new OwnerIncomeRow(
                            resultSet.getInt("owner_id"),
                            resultSet.getString("owner_name"),
                            resultSet.getInt("contracts_count"),
                            readMoney(resultSet, "total_income")));
                }
            }
        } catch (SQLException exception) {
            throw new DatabaseException("Failed to build owner income report", exception);
        }
        return rows;
    }

    @Override
    public List<ApartmentRatingRow> findApartmentRating(int minContracts) {
        List<ApartmentRatingRow> rows = new ArrayList<>();
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(APARTMENT_RATING_SQL)) {
            statement.setString(1, ContractStatus.CANCELLED.name());
            statement.setInt(2, minContracts);
            try (ResultSet resultSet = statement.executeQuery()) {
                while (resultSet.next()) {
                    rows.add(new ApartmentRatingRow(
                            resultSet.getInt("apartment_id"),
                            resultSet.getString("address"),
                            resultSet.getInt("rooms"),
                            resultSet.getString("owner_name"),
                            resultSet.getInt("contracts_count"),
                            readMoney(resultSet, "total_income")));
                }
            }
        } catch (SQLException exception) {
            throw new DatabaseException("Failed to build apartment rating report", exception);
        }
        return rows;
    }

    @Override
    public List<RoomsStatsRow> findRoomsStats() {
        List<RoomsStatsRow> rows = new ArrayList<>();
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(ROOMS_STATS_SQL);
             ResultSet resultSet = statement.executeQuery()) {
            while (resultSet.next()) {
                rows.add(new RoomsStatsRow(
                        resultSet.getInt("rooms"),
                        resultSet.getInt("apartments_count"),
                        readMoney(resultSet, "avg_price_per_day"),
                        readMoney(resultSet, "min_price_per_day"),
                        readMoney(resultSet, "max_price_per_day")));
            }
        } catch (SQLException exception) {
            throw new DatabaseException("Failed to build rooms statistics report", exception);
        }
        return rows;
    }

    // Деньги читаем как BigDecimal и приводим к двум знакам: 100 превращается в 100.00, а не остаётся "100"
    private BigDecimal readMoney(ResultSet resultSet, String column) throws SQLException {
        return resultSet.getBigDecimal(column).setScale(MONEY_SCALE, RoundingMode.HALF_UP);
    }
}
