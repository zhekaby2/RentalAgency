package web.handlers;

import com.google.gson.Gson;
import com.sun.net.httpserver.HttpExchange;
import dto.AuthenticatedUser;
import exception.EntityNotFoundException;
import service.AuthService;
import service.ReportService;

import java.io.IOException;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.nio.charset.StandardCharsets;

/**
 * Отчёты: GET /api/reports/{owner-income | apartment-rating | rooms-stats} отдаёт JSON,
 * тот же адрес с суффиксом /csv отдаёт файл для скачивания. Доступно обеим ролям (ADMIN и MANAGER),
 * но только после входа: проверку сессии делает SecuredHandler.
 */
public class ReportHandler extends SecuredHandler {
    private static final String BASE_PATH = "/api/reports";
    private static final String OWNER_INCOME_PATH = BASE_PATH + "/owner-income";
    private static final String APARTMENT_RATING_PATH = BASE_PATH + "/apartment-rating";
    private static final String ROOMS_STATS_PATH = BASE_PATH + "/rooms-stats";
    private static final String CSV_SUFFIX = "/csv";
    private static final String OWNER_INCOME_CSV_PATH = OWNER_INCOME_PATH + CSV_SUFFIX;
    private static final String APARTMENT_RATING_CSV_PATH = APARTMENT_RATING_PATH + CSV_SUFFIX;
    private static final String ROOMS_STATS_CSV_PATH = ROOMS_STATS_PATH + CSV_SUFFIX;

    private static final String MIN_CONTRACTS_PARAM = "minContracts";
    private static final String CONTENT_TYPE_CSV = "text/csv; charset=UTF-8";

    private final ReportService reportService;
    private final Gson gson;

    public ReportHandler(ReportService reportService, AuthService authService) {
        super(authService);
        this.reportService = reportService;
        this.gson = new Gson();
    }

    @Override
    protected void handleSecured(HttpExchange exchange, AuthenticatedUser user) throws IOException {
        // Роль не проверяем: отчёты можно смотреть и администратору, и менеджеру (они только читают данные)
        if (!HTTP_GET_METHOD.equalsIgnoreCase(exchange.getRequestMethod())) {
            sendError(exchange, HttpURLConnection.HTTP_BAD_METHOD, "Метод не поддерживается");
            return;
        }

        switch (exchange.getRequestURI().getPath()) {
            case OWNER_INCOME_PATH ->
                    sendJson(exchange, HttpURLConnection.HTTP_OK, gson.toJson(reportService.getOwnerIncomeReport()));
            case APARTMENT_RATING_PATH ->
                    sendJson(exchange, HttpURLConnection.HTTP_OK, gson.toJson(reportService.getApartmentRatingReport(parseMinContracts(exchange))));
            case ROOMS_STATS_PATH ->
                    sendJson(exchange, HttpURLConnection.HTTP_OK, gson.toJson(reportService.getRoomsStatsReport()));
            case OWNER_INCOME_CSV_PATH ->
                    sendCsv(exchange, "owner-income.csv", reportService.exportOwnerIncomeCsv());
            case APARTMENT_RATING_CSV_PATH ->
                    sendCsv(exchange, "apartment-rating.csv", reportService.exportApartmentRatingCsv(parseMinContracts(exchange)));
            case ROOMS_STATS_CSV_PATH ->
                    sendCsv(exchange, "rooms-stats.csv", reportService.exportRoomsStatsCsv());
            default -> throw new EntityNotFoundException("Адрес не найден");
        }
    }

    // ?minContracts=2 -> 2. Параметра нет -> null (значение по умолчанию выберет сервис). Не число -> ValidationException (400)
    private Integer parseMinContracts(HttpExchange exchange) {
        return parseOptionalInt(parseQueryParams(exchange).get(MIN_CONTRACTS_PARAM), MIN_CONTRACTS_PARAM);
    }

    // Content-Disposition: attachment говорит браузеру сохранить ответ как файл, а не показывать его на странице
    private void sendCsv(HttpExchange exchange, String fileName, String csv) throws IOException {
        byte[] responseBytes = csv.getBytes(StandardCharsets.UTF_8);
        exchange.getResponseHeaders().set("Content-Type", CONTENT_TYPE_CSV);
        exchange.getResponseHeaders().set("Content-Disposition", "attachment; filename=\"" + fileName + "\"");
        exchange.sendResponseHeaders(HttpURLConnection.HTTP_OK, responseBytes.length);
        try (OutputStream outputStream = exchange.getResponseBody()) {
            outputStream.write(responseBytes);
        }
    }
}
