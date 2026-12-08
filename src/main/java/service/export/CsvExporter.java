package service.export;

import dto.ApartmentRatingRow;
import dto.OwnerIncomeRow;
import dto.RoomsStatsRow;

import java.math.BigDecimal;
import java.util.List;

/**
 * Превращает строки отчётов в текст CSV для Excel.
 * Формат: кодировка UTF-8 с BOM (иначе Excel покажет кириллицу кракозябрами), разделитель ";",
 * десятичная запятая (в русской версии Excel число "100.50" с точкой считается текстом, а "100,50" числом).
 * Данные пользователей, начинающиеся с "=", "+", "-" или "@", Excel мог бы выполнить как формулу.
 * Здесь таких значений быть не может: ФИО начинается с буквы, адрес с буквы или цифры (см. InputValidator).
 */
public class CsvExporter {
    // Символ U+FEFF, при кодировании в UTF-8 это три байта EF BB BF в начале файла
    private static final String BOM = "\uFEFF";
    private static final String DELIMITER = ";";
    private static final String LINE_END = "\r\n";
    private static final String QUOTE = "\"";

    public String ownerIncome(List<OwnerIncomeRow> rows) {
        List<List<String>> table = rows.stream()
                .map(row -> List.of(
                        String.valueOf(row.ownerId()),
                        row.ownerName(),
                        String.valueOf(row.contractsCount()),
                        formatMoney(row.totalIncome())))
                .toList();
        return build(List.of("ID владельца", "ФИО владельца", "Договоров", "Сумма"), table);
    }

    public String apartmentRating(List<ApartmentRatingRow> rows) {
        List<List<String>> table = rows.stream()
                .map(row -> List.of(
                        String.valueOf(row.apartmentId()),
                        row.address(),
                        String.valueOf(row.rooms()),
                        row.ownerName(),
                        String.valueOf(row.contractsCount()),
                        formatMoney(row.totalIncome())))
                .toList();
        return build(List.of("ID квартиры", "Адрес", "Комнат", "Владелец", "Договоров", "Сумма"), table);
    }

    public String roomsStats(List<RoomsStatsRow> rows) {
        List<List<String>> table = rows.stream()
                .map(row -> List.of(
                        String.valueOf(row.rooms()),
                        String.valueOf(row.apartmentsCount()),
                        formatMoney(row.avgPricePerDay()),
                        formatMoney(row.minPricePerDay()),
                        formatMoney(row.maxPricePerDay())))
                .toList();
        return build(List.of("Комнат", "Квартир", "Средняя цена за сутки", "Минимальная цена за сутки", "Максимальная цена за сутки"), table);
    }

    // BOM, затем строка заголовков, затем строки данных. Каждая строка заканчивается \r\n (стандарт CSV)
    private String build(List<String> header, List<List<String>> rows) {
        StringBuilder csv = new StringBuilder(BOM);
        appendLine(csv, header);
        for (List<String> row : rows) {
            appendLine(csv, row);
        }
        return csv.toString();
    }

    private void appendLine(StringBuilder csv, List<String> fields) {
        csv.append(String.join(DELIMITER, fields.stream().map(this::escape).toList())).append(LINE_END);
    }

    // Поле с ";", кавычкой или переводом строки берётся в кавычки, а кавычка внутри поля удваивается: ООО "Дом" -> "ООО ""Дом"""
    private String escape(String value) {
        boolean needsQuotes = value.contains(DELIMITER) || value.contains(QUOTE)
                || value.contains("\n") || value.contains("\r");
        if (!needsQuotes) {
            return value;
        }
        return QUOTE + value.replace(QUOTE, QUOTE + QUOTE) + QUOTE;
    }

    // toPlainString не использует экспоненту (1E+3), а точку меняем на запятую
    private String formatMoney(BigDecimal amount) {
        return amount.toPlainString().replace('.', ',');
    }
}
