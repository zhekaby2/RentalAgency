package dto;

import java.math.BigDecimal;

/** Строка отчёта «Рейтинг квартир»: число договоров (без отменённых) и их общая сумма по квартире. */
public record ApartmentRatingRow(int apartmentId, String address, int rooms, String ownerName,
                                 int contractsCount, BigDecimal totalIncome) {
}
