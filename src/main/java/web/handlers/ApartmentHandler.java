package web.handlers;

import com.google.gson.Gson;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;
import exception.ValidationException;
import model.Apartment;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import service.ApartmentService;

import java.io.IOException;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.nio.charset.StandardCharsets;
import java.util.List;

public class ApartmentHandler implements HttpHandler {
    private static final Logger LOGGER = LoggerFactory.getLogger(ApartmentHandler.class);

    private static final String CONTENT_TYPE_JSON = "application/json; charset=UTF-8";
    private static final String HTTP_GET_METHOD = "GET";
    private static final String HTTP_POST_METHOD = "POST";
    private static final String HTTP_DELETE_METHOD = "DELETE";
    private static final String HTTP_OPTIONS_METHOD = "OPTIONS";

    private final ApartmentService apartmentService;
    private final Gson gson;

    public ApartmentHandler(ApartmentService apartmentService) {
        this.apartmentService = apartmentService;
        this.gson = new Gson();
    }

    @Override
    public void handle(HttpExchange exchange) throws IOException {
        exchange.getResponseHeaders().add("Access-Control-Allow-Origin", "*");
        exchange.getResponseHeaders().add("Access-Control-Allow-Methods", "GET, POST, DELETE, OPTIONS");
        exchange.getResponseHeaders().add("Access-Control-Allow-Headers", "Content-Type");
        exchange.getResponseHeaders().add("Content-Type", CONTENT_TYPE_JSON);

        String method = exchange.getRequestMethod();
        String path = exchange.getRequestURI().getPath();

        // Обработка preflight-запроса CORS
        if (HTTP_OPTIONS_METHOD.equalsIgnoreCase(method)) {
            exchange.sendResponseHeaders(HttpURLConnection.HTTP_OK, -1);
            exchange.close();
            return;
        }

        if (HTTP_GET_METHOD.equalsIgnoreCase(method)) {
            handleGet(exchange);
        } else if (HTTP_POST_METHOD.equalsIgnoreCase(method)) {
            handlePost(exchange);
        } else if (HTTP_DELETE_METHOD.equalsIgnoreCase(method)) {
            handleDelete(exchange, path);
        } else {
            sendResponse(exchange, HttpURLConnection.HTTP_BAD_METHOD, "Method Not Allowed");
        }
    }

    private void handleGet(HttpExchange exchange) throws IOException {
        try {
            List<Apartment> apartments = apartmentService.getAllApartments();
            String jsonResponse = gson.toJson(apartments);
            sendResponse(exchange, HttpURLConnection.HTTP_OK, jsonResponse);
        } catch (Exception exception) {
            LOGGER.error("Error retrieving apartments", exception);
            sendResponse(exchange, HttpURLConnection.HTTP_INTERNAL_ERROR, "Internal Server Error");
        }
    }

    private void handlePost(HttpExchange exchange) throws IOException {
        try {
            String body = new String(exchange.getRequestBody().readAllBytes(), StandardCharsets.UTF_8);
            Apartment apartment = gson.fromJson(body, Apartment.class);
            apartmentService.createApartment(apartment);
            sendResponse(exchange, HttpURLConnection.HTTP_OK, "{\"message\":\"Created\"}");
        } catch (ValidationException exception) {
            sendResponse(exchange, HttpURLConnection.HTTP_BAD_REQUEST, exception.getMessage());
        } catch (Exception exception) {
            LOGGER.error("Error creating apartment", exception);
            sendResponse(exchange, HttpURLConnection.HTTP_INTERNAL_ERROR, "Internal Server Error");
        }
    }

    private void handleDelete(HttpExchange exchange, String path) throws IOException {
        try {
            String[] parts = path.split("/");
            int id = Integer.parseInt(parts[parts.length - 1]);

            apartmentService.deleteApartment(id);
            sendResponse(exchange, HttpURLConnection.HTTP_OK, "{\"message\":\"Deleted\"}");
        } catch (NumberFormatException exception) {
            sendResponse(exchange, HttpURLConnection.HTTP_BAD_REQUEST, "Invalid ID format");
        } catch (Exception exception) {
            LOGGER.error("Error deleting apartment", exception);
            sendResponse(exchange, HttpURLConnection.HTTP_INTERNAL_ERROR, "Internal Server Error");
        }
    }

    private void sendResponse(HttpExchange exchange, int statusCode, String responseText) throws IOException {
        byte[] responseBytes = responseText.getBytes(StandardCharsets.UTF_8);
        exchange.sendResponseHeaders(statusCode, responseBytes.length);
        try (OutputStream outputStream = exchange.getResponseBody()) {
            outputStream.write(responseBytes);
        }
    }
}