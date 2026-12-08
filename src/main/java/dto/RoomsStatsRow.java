package dto;

import java.math.BigDecimal;

/** Строка отчёта «Квартиры по числу комнат»: сколько квартир и какая у них цена за сутки (средняя, минимальная, максимальная). */
public record RoomsStatsRow(int rooms, int apartmentsCount, BigDecimal avgPricePerDay,
                            BigDecimal minPricePerDay, BigDecimal maxPricePerDay) {
}
