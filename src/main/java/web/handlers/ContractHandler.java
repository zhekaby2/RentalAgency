package web.handlers;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import com.sun.net.httpserver.HttpExchange;
import exception.ValidationException;
import model.Contract;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import service.ContractService;
import web.LocalDateAdapter;

import java.io.IOException;
import java.net.HttpURLConnection;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.List;

public class ContractHandler extends BaseHandler {
    private static final Logger LOGGER = LoggerFactory.getLogger(ContractHandler.class);

    private static final String HTTP_GET_METHOD = "GET";
    private static final String HTTP_POST_METHOD = "POST";

    private final ContractService contractService;
    private final Gson gson;

    public ContractHandler(ContractService contractService) {
        this.contractService = contractService;
        this.gson = new GsonBuilder()
                .registerTypeAdapter(LocalDate.class, new LocalDateAdapter())
                .create();
    }

    @Override
    public void handle(HttpExchange exchange) throws IOException {
        String method = exchange.getRequestMethod();
        String path = exchange.getRequestURI().getPath();

        try {
            if (HTTP_GET_METHOD.equalsIgnoreCase(method)) {
                handleGet(exchange);
            } else if (HTTP_POST_METHOD.equalsIgnoreCase(method)) {
                handlePost(exchange);
            } else {
                sendError(exchange, HttpURLConnection.HTTP_BAD_METHOD, "Метод не поддерживается");
            }
        } catch (ValidationException exception) {
            sendError(exchange, HttpURLConnection.HTTP_BAD_REQUEST, exception.getMessage());
        } catch (Exception exception) {
            LOGGER.error("Error handling " + method + " " + path, exception);
            sendError(exchange, HttpURLConnection.HTTP_INTERNAL_ERROR, "Внутренняя ошибка сервера");
        }
    }

    private void handleGet(HttpExchange exchange) throws IOException {
        List<Contract> contracts = contractService.getAllContracts();
        sendJson(exchange, HttpURLConnection.HTTP_OK, gson.toJson(contracts));
    }

    private void handlePost(HttpExchange exchange) throws IOException {
        JsonObject json = parseJson(readBody(exchange));

        int apartmentId;
        String clientName;
        LocalDate startDate;
        LocalDate endDate;
        try {
            apartmentId = requireField(json, "apartmentId", "квартира").getAsInt();
            clientName = requireField(json, "clientName", "ФИО клиента").getAsString();
            startDate = LocalDate.parse(requireField(json, "startDate", "дата начала").getAsString());
            endDate = LocalDate.parse(requireField(json, "endDate", "дата окончания").getAsString());
        } catch (NumberFormatException | DateTimeParseException | IllegalStateException | UnsupportedOperationException exception) {
            throw new ValidationException("Некорректные данные в запросе");
        }

        contractService.createContract(apartmentId, clientName, startDate, endDate);
        sendJson(exchange, HttpURLConnection.HTTP_CREATED, "{\"message\":\"Created\"}");
    }

    private JsonObject parseJson(String body) {
        JsonObject json;
        try {
            json = gson.fromJson(body, JsonObject.class);
        } catch (JsonParseException exception) {
            throw new ValidationException("Некорректные данные в запросе");
        }
        if (json == null) {
            throw new ValidationException("Тело запроса пустое");
        }
        return json;
    }

    // Возвращает поле JSON или сообщает пользователю, какое поле не заполнено
    private JsonElement requireField(JsonObject json, String field, String label) {
        JsonElement element = json.get(field);
        if (element == null || element.isJsonNull()) {
            throw new ValidationException("Не заполнено поле: " + label);
        }
        return element;
    }
}
