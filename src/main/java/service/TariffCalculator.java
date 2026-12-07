package service;

import model.Apartment;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.Period;

/**
 * Расчёт стоимости аренды: полные месяцы считаются по цене за месяц,
 * остаток дней - по цене за сутки. Дата окончания в расчёт не входит (считаются ночи).
 */
public class TariffCalculator {
    private static final int MONEY_SCALE = 2;

    public BigDecimal calculate(Apartment apartment, LocalDate startDate, LocalDate endDate) {
        Period period = Period.between(startDate, endDate);
        long months = period.toTotalMonths();
        long days = period.getDays();
        if (months == 0 && days == 0) {
            days = 1; // начало и конец в один день: минимум одни сутки
        }

        BigDecimal monthsCost = apartment.getPricePerMonth().multiply(BigDecimal.valueOf(months));
        BigDecimal daysCost = apartment.getPricePerDay().multiply(BigDecimal.valueOf(days));
        return monthsCost.add(daysCost).setScale(MONEY_SCALE, RoundingMode.HALF_UP);
    }
}
