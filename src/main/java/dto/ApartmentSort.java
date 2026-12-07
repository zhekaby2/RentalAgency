package dto;

import db.DatabaseConnection;

/**
 * Белый список сортировок. Часть ORDER BY нельзя передать через "?" в PreparedStatement,
 * поэтому в SQL попадает только готовая строка из этого enum, а не текст, пришедший от клиента.
 */
public enum ApartmentSort {
    ADDRESS_ASC(DatabaseConnection.LOWER_FUNCTION + "(address) ASC"),
    PRICE_ASC("price_per_day ASC"),
    PRICE_DESC("price_per_day DESC"),
    ROOMS_ASC("rooms ASC"),
    ROOMS_DESC("rooms DESC");

    private final String orderBy;

    ApartmentSort(String orderBy) {
        this.orderBy = orderBy;
    }

    public String getOrderBy() {
        return orderBy;
    }
}
