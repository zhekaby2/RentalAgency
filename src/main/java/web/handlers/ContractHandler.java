package web.handlers;

import com.google.gson.Gson;
import com.google.gson.JsonObject;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;
import exception.ValidationException;
import model.Contract;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import service.ApartmentService;
import service.ContractService;

import java.io.IOException;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.util.List;

public class ContractHandler implements HttpHandler {
    private static final Logger LOGGER = LoggerFactory.getLogger(ContractHandler.class);
    private static final String CONTENT_TYPE_JSON = "application/json; charset=UTF-8";

    private final ContractService contractService;
    private final ApartmentService apartmentService;
    private final Gson gson;

    public ContractHandler(ContractService contractService, ApartmentService apartmentService) {
        this.contractService = contractService;
        this.apartmentService = apartmentService;
        this.gson = new com.google.gson.GsonBuilder()
                .registerTypeAdapter(java.time.LocalDate.class, new web.LocalDateAdapter())
                .create();
    }

    @Override
    public void handle(HttpExchange exchange) throws IOException {
        exchange.getResponseHeaders().add("Access-Control-Allow-Origin", "*");
        exchange.getResponseHeaders().add("Access-Control-Allow-Methods", "GET, POST, OPTIONS");
        exchange.getResponseHeaders().add("Access-Control-Allow-Headers", "Content-Type");
        exchange.getResponseHeaders().add("Content-Type", CONTENT_TYPE_JSON);

        String method = exchange.getRequestMethod();

        if ("OPTIONS".equalsIgnoreCase(method)) {
            exchange.sendResponseHeaders(HttpURLConnection.HTTP_OK, -1);
            exchange.close();
            return;
        }

        if ("GET".equalsIgnoreCase(method)) {
            handleGet(exchange);
        } else if ("POST".equalsIgnoreCase(method)) {
            handlePost(exchange);
        } else {
            sendResponse(exchange, HttpURLConnection.HTTP_BAD_METHOD, "Method Not Allowed");
        }
    }

    private void handleGet(HttpExchange exchange) throws IOException {
        try {
            List<Contract> contracts = contractService.getAllContracts();
            String jsonResponse = gson.toJson(contracts);
            sendResponse(exchange, HttpURLConnection.HTTP_OK, jsonResponse);
        } catch (Exception exception) {
            LOGGER.error("Error retrieving contracts", exception);
            sendResponse(exchange, HttpURLConnection.HTTP_INTERNAL_ERROR, "Internal Server Error");
        }
    }

    private void handlePost(HttpExchange exchange) throws IOException {
        try {
            String body = new String(exchange.getRequestBody().readAllBytes(), StandardCharsets.UTF_8);
            JsonObject jsonObject = gson.fromJson(body, JsonObject.class);

            int apartmentId = jsonObject.get("apartmentId").getAsInt();
            String clientName = jsonObject.get("clientName").getAsString();
            LocalDate startDate = LocalDate.parse(jsonObject.get("startDate").getAsString());
            LocalDate endDate = LocalDate.parse(jsonObject.get("endDate").getAsString());

            contractService.createContract(apartmentId, clientName, startDate, endDate);

            sendResponse(exchange, HttpURLConnection.HTTP_OK, "{\"message\":\"Created\"}");
        } catch (ValidationException exception) {
            sendResponse(exchange, HttpURLConnection.HTTP_BAD_REQUEST, exception.getMessage());
        } catch (Exception exception) {
            LOGGER.error("Error creating contract", exception);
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