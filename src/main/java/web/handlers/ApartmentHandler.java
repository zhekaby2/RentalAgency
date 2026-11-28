package web.handlers;

import com.google.gson.Gson;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;
import model.Apartment;
import service.ApartmentService;

import java.io.IOException;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;
import java.util.List;

public class ApartmentHandler implements HttpHandler {
    private static final int HTTP_OK = 200;
    private static final int HTTP_METHOD_NOT_ALLOWED = 405;
    private static final String HTTP_GET_METHOD = "GET";
    private static final String CONTENT_TYPE_JSON = "application/json; charset=UTF-8";

    private final ApartmentService apartmentService;
    private final Gson gson;

    public ApartmentHandler(ApartmentService apartmentService) {
        this.apartmentService = apartmentService;
        this.gson = new Gson();
    }

    @Override
    public void handle(HttpExchange exchange) throws IOException {
        exchange.getResponseHeaders().add("Access-Control-Allow-Origin", "*");
        exchange.getResponseHeaders().add("Content-Type", CONTENT_TYPE_JSON);

        String method = exchange.getRequestMethod();

        if (HTTP_GET_METHOD.equalsIgnoreCase(method)) {
            handleGet(exchange);
        } else {
            sendResponse(exchange, HTTP_METHOD_NOT_ALLOWED, "Method Not Allowed");
        }
    }

    private void handleGet(HttpExchange exchange) throws IOException {
        List<Apartment> apartments = apartmentService.getAllApartments();
        String jsonResponse = gson.toJson(apartments);

        exchange.sendResponseHeaders(HTTP_OK, jsonResponse.getBytes(StandardCharsets.UTF_8).length);
        try (OutputStream outputStream = exchange.getResponseBody()) {
            outputStream.write(jsonResponse.getBytes(StandardCharsets.UTF_8));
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