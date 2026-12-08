package web.handlers;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonObject;
import com.sun.net.httpserver.HttpExchange;
import dto.AuthenticatedUser;
import exception.EntityNotFoundException;
import exception.ValidationException;
import model.Contract;
import model.ContractStatus;
import service.AuthService;
import service.ContractService;
import web.LocalDateAdapter;

import java.io.IOException;
import java.net.HttpURLConnection;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.List;

public class ContractHandler extends SecuredHandler {
    private static final String BASE_PATH = "/api/contracts";
    private static final String STATUS_PATH_SUFFIX = "/status";

    private final ContractService contractService;
    private final Gson gson;

    public ContractHandler(ContractService contractService, AuthService authService) {
        super(authService);
        this.contractService = contractService;
        this.gson = new GsonBuilder()
                .registerTypeAdapter(LocalDate.class, new LocalDateAdapter())
                .create();
    }

    @Override
    protected void handleSecured(HttpExchange exchange, AuthenticatedUser user) throws IOException {
        String method = exchange.getRequestMethod();
        String path = exchange.getRequestURI().getPath();

        if (HTTP_GET_METHOD.equalsIgnoreCase(method)) {
            handleGet(exchange, path);
        } else if (HTTP_POST_METHOD.equalsIgnoreCase(method)) {
            handlePost(exchange);
        } else if (HTTP_PUT_METHOD.equalsIgnoreCase(method)) {
            handlePutStatus(exchange, path);
        } else if (HTTP_DELETE_METHOD.equalsIgnoreCase(method)) {
            requireAdmin(user);
            handleDelete(exchange, path);
        } else {
            sendError(exchange, HttpURLConnection.HTTP_BAD_METHOD, "Метод не поддерживается");
        }
    }

    private void handleGet(HttpExchange exchange, String path) throws IOException {
        if (!isCollectionPath(path, BASE_PATH)) {
            throw new EntityNotFoundException("Адрес не найден");
        }
        List<Contract> contracts = contractService.getAllContracts();
        sendJson(exchange, HttpURLConnection.HTTP_OK, gson.toJson(contracts));
    }

    private void handlePost(HttpExchange exchange) throws IOException {
        JsonObject json = parseJsonObject(gson, readBody(exchange));

        int apartmentId;
        String clientName;
        LocalDate startDate;
        LocalDate endDate;
        try {
            apartmentId = requireField(json, "apartmentId", "квартира").getAsInt();
            clientName = requireString(json, "clientName", "ФИО клиента");
            startDate = LocalDate.parse(requireString(json, "startDate", "дата начала"));
            endDate = LocalDate.parse(requireString(json, "endDate", "дата окончания"));
        } catch (NumberFormatException | DateTimeParseException | IllegalStateException | UnsupportedOperationException exception) {
            throw new ValidationException("Некорректные данные в запросе");
        }

        contractService.createContract(apartmentId, clientName, startDate, endDate);
        sendJson(exchange, HttpURLConnection.HTTP_CREATED, "{\"message\":\"Created\"}");
    }

    // PUT /api/contracts/{id}/status с телом {"status": "CANCELLED"}
    private void handlePutStatus(HttpExchange exchange, String path) throws IOException {
        if (!path.endsWith(STATUS_PATH_SUFFIX)) {
            throw new ValidationException("Неверный адрес запроса");
        }
        int id = parseIdFromPath(path.substring(0, path.length() - STATUS_PATH_SUFFIX.length()));

        JsonObject json = parseJsonObject(gson, readBody(exchange));
        ContractStatus newStatus = parseOptionalEnum(requireString(json, "status", "статус"), ContractStatus.class, "status");

        contractService.changeStatus(id, newStatus);
        sendJson(exchange, HttpURLConnection.HTTP_OK, "{\"message\":\"Updated\"}");
    }

    private void handleDelete(HttpExchange exchange, String path) throws IOException {
        contractService.deleteContract(parseIdFromPath(path));
        sendJson(exchange, HttpURLConnection.HTTP_OK, "{\"message\":\"Deleted\"}");
    }
}
