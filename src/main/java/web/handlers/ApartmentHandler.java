package web.handlers;

import com.google.gson.Gson;
import com.google.gson.JsonParseException;
import com.sun.net.httpserver.HttpExchange;
import exception.ValidationException;
import model.Apartment;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import service.ApartmentService;

import java.io.IOException;
import java.net.HttpURLConnection;
import java.util.List;

public class ApartmentHandler extends BaseHandler {
    private static final Logger LOGGER = LoggerFactory.getLogger(ApartmentHandler.class);

    private static final String HTTP_GET_METHOD = "GET";
    private static final String HTTP_POST_METHOD = "POST";
    private static final String HTTP_DELETE_METHOD = "DELETE";

    private final ApartmentService apartmentService;
    private final Gson gson;

    public ApartmentHandler(ApartmentService apartmentService) {
        this.apartmentService = apartmentService;
        this.gson = new Gson();
    }

    @Override
    public void handle(HttpExchange exchange) throws IOException {
        String method = exchange.getRequestMethod();
        String path = exchange.getRequestURI().getPath();

        // Все ошибки обрабатываются в одном месте: здесь исключение превращается в код ответа
        try {
            if (HTTP_GET_METHOD.equalsIgnoreCase(method)) {
                handleGet(exchange);
            } else if (HTTP_POST_METHOD.equalsIgnoreCase(method)) {
                handlePost(exchange);
            } else if (HTTP_DELETE_METHOD.equalsIgnoreCase(method)) {
                handleDelete(exchange, path);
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
        List<Apartment> apartments = apartmentService.getAllApartments();
        sendJson(exchange, HttpURLConnection.HTTP_OK, gson.toJson(apartments));
    }

    private void handlePost(HttpExchange exchange) throws IOException {
        Apartment apartment = parseApartment(readBody(exchange));
        apartmentService.createApartment(apartment);
        sendJson(exchange, HttpURLConnection.HTTP_CREATED, "{\"message\":\"Created\"}");
    }

    private void handleDelete(HttpExchange exchange, String path) throws IOException {
        int id = parseIdFromPath(path);
        apartmentService.deleteApartment(id);
        sendJson(exchange, HttpURLConnection.HTTP_OK, "{\"message\":\"Deleted\"}");
    }

    private Apartment parseApartment(String body) {
        Apartment apartment;
        try {
            apartment = gson.fromJson(body, Apartment.class);
        } catch (JsonParseException exception) {
            throw new ValidationException("Некорректные данные в запросе");
        }
        if (apartment == null) {
            throw new ValidationException("Тело запроса пустое");
        }
        return apartment;
    }

    private int parseIdFromPath(String path) {
        String[] parts = path.split("/");
        try {
            return Integer.parseInt(parts[parts.length - 1]);
        } catch (NumberFormatException exception) {
            throw new ValidationException("Некорректный ID в адресе запроса");
        }
    }
}
