package service;

import dto.ApartmentRatingRow;
import dto.OwnerIncomeRow;
import dto.RoomsStatsRow;

import java.util.List;

public interface ReportService {
    List<OwnerIncomeRow> getOwnerIncomeReport();
    List<ApartmentRatingRow> getApartmentRatingReport(Integer minContracts);
    List<RoomsStatsRow> getRoomsStatsReport();

    // Содержимое CSV-файла целиком (в UTF-8 с BOM). Отправкой файла занимается веб-слой
    String exportOwnerIncomeCsv();
    String exportApartmentRatingCsv(Integer minContracts);
    String exportRoomsStatsCsv();
}
