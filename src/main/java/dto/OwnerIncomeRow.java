package dto;

import java.math.BigDecimal;

/**
 * Строка отчёта «Доход по владельцам»: сколько у владельца договоров и на какую сумму.
 * Отменённые договоры не учитываются. record создаёт конструктор и геттеры (ownerId(), totalIncome() ...) сам.
 */
public record OwnerIncomeRow(int ownerId, String ownerName, int contractsCount, BigDecimal totalIncome) {
}
