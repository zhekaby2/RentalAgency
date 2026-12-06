package web.handlers;

import com.google.gson.Gson;
import com.google.gson.JsonObject;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;

import java.io.IOException;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;

/**
 * Общий код для всех обработчиков: чтение тела запроса и отправка JSON-ответов.
 * Вынесен в отдельный класс, чтобы не дублировать его в каждом обработчике.
 */
public abstract class BaseHandler implements HttpHandler {
    private static final String CONTENT_TYPE_JSON = "application/json; charset=UTF-8";
    private static final String ERROR_FIELD = "error";
    private static final Gson ERROR_GSON = new Gson();

    protected String readBody(HttpExchange exchange) throws IOException {
        return new String(exchange.getRequestBody().readAllBytes(), StandardCharsets.UTF_8);
    }

    protected void sendJson(HttpExchange exchange, int statusCode, String json) throws IOException {
        byte[] responseBytes = json.getBytes(StandardCharsets.UTF_8);
        exchange.getResponseHeaders().set("Content-Type", CONTENT_TYPE_JSON);
        exchange.sendResponseHeaders(statusCode, responseBytes.length);
        try (OutputStream outputStream = exchange.getResponseBody()) {
            outputStream.write(responseBytes);
        }
    }

    // Ошибка всегда отправляется в одном формате: {"error": "текст"}
    protected void sendError(HttpExchange exchange, int statusCode, String message) throws IOException {
        JsonObject body = new JsonObject();
        body.addProperty(ERROR_FIELD, message);
        sendJson(exchange, statusCode, ERROR_GSON.toJson(body));
    }
}
