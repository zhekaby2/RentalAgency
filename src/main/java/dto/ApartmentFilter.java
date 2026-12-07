package dto;

import model.ApartmentStatus;

import java.math.BigDecimal;

/**
 * Условия поиска квартир. Любое поле может быть null: тогда это условие не применяется.
 * record создаёт конструктор, геттеры (status(), rooms() ...) и неизменяемые поля сам.
 */
public record ApartmentFilter(
        ApartmentStatus status,
        Integer rooms,
        BigDecimal minPrice,
        BigDecimal maxPrice,
        String address,
        ApartmentSort sort) {

    // Компактный конструктор: если сортировка не задана, берём сортировку по адресу
    public ApartmentFilter {
        if (sort == null) {
            sort = ApartmentSort.ADDRESS_ASC;
        }
    }
}
