package dao;

import dto.ApartmentRatingRow;
import dto.OwnerIncomeRow;
import dto.RoomsStatsRow;

import java.util.List;

public interface ReportDao {
    List<OwnerIncomeRow> findOwnerIncome();
    List<ApartmentRatingRow> findApartmentRating(int minContracts);
    List<RoomsStatsRow> findRoomsStats();
}
