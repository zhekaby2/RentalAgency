package service.impl;

import dao.ReportDao;
import dto.ApartmentRatingRow;
import dto.OwnerIncomeRow;
import dto.RoomsStatsRow;
import exception.ValidationException;
import service.ReportService;
import service.export.CsvExporter;

import java.util.List;

public class ReportServiceImpl implements ReportService {
    // Если минимум договоров не указан, в рейтинг попадают все квартиры, у которых есть хотя бы один договор
    private static final int DEFAULT_MIN_CONTRACTS = 1;

    private final ReportDao reportDao;
    private final CsvExporter csvExporter;

    // Внедрение зависимостей через конструктор: оба объекта создаёт Main
    public ReportServiceImpl(ReportDao reportDao, CsvExporter csvExporter) {
        this.reportDao = reportDao;
        this.csvExporter = csvExporter;
    }

    @Override
    public List<OwnerIncomeRow> getOwnerIncomeReport() {
        return reportDao.findOwnerIncome();
    }

    @Override
    public List<ApartmentRatingRow> getApartmentRatingReport(Integer minContracts) {
        return reportDao.findApartmentRating(resolveMinContracts(minContracts));
    }

    @Override
    public List<RoomsStatsRow> getRoomsStatsReport() {
        return reportDao.findRoomsStats();
    }

    @Override
    public String exportOwnerIncomeCsv() {
        return csvExporter.ownerIncome(getOwnerIncomeReport());
    }

    @Override
    public String exportApartmentRatingCsv(Integer minContracts) {
        return csvExporter.apartmentRating(getApartmentRatingReport(minContracts));
    }

    @Override
    public String exportRoomsStatsCsv() {
        return csvExporter.roomsStats(getRoomsStatsReport());
    }

    // Бизнес-правило проверяется в сервисе, а не в handler: null означает "не задано", число меньше 1 - ошибка пользователя
    private int resolveMinContracts(Integer minContracts) {
        if (minContracts == null) {
            return DEFAULT_MIN_CONTRACTS;
        }
        if (minContracts < DEFAULT_MIN_CONTRACTS) {
            throw new ValidationException("Минимальное число договоров должно быть не меньше " + DEFAULT_MIN_CONTRACTS);
        }
        return minContracts;
    }
}
