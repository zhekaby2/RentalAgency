package web.handlers;

import com.google.gson.Gson;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;
import exception.AccessDeniedException;
import exception.AuthenticationException;
import exception.EntityNotFoundException;
import exception.ValidationException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.io.OutputStream;
import java.math.BigDecimal;
import java.net.HttpURLConnection;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * Общий код для всех обработчиков: перехват ошибок в одном месте, чтение запроса и отправка JSON-ответов.
 * Паттерн "шаблонный метод": handle() фиксирует порядок (выполнить, поймать ошибки, ответить),
 * а что именно выполнить, решает наследник в методе handleRequest().
 */
public abstract class BaseHandler implements HttpHandler {
    private static final Logger LOGGER = LoggerFactory.getLogger(BaseHandler.class);

    protected static final String HTTP_GET_METHOD = "GET";
    protected static final String HTTP_POST_METHOD = "POST";
    protected static final String HTTP_PUT_METHOD = "PUT";
    protected static final String HTTP_DELETE_METHOD = "DELETE";

    protected static final String SESSION_COOKIE_NAME = "SESSION";

    private static final String CONTENT_TYPE_JSON = "application/json; charset=UTF-8";
    private static final String ERROR_FIELD = "error";
    private static final Gson ERROR_GSON = new Gson();

    @Override
    public final void handle(HttpExchange exchange) throws IOException {
        try {
            handleRequest(exchange);
        } catch (ValidationException exception) {
            sendError(exchange, HttpURLConnection.HTTP_BAD_REQUEST, exception.getMessage());
        } catch (AuthenticationException exception) {
            sendError(exchange, HttpURLConnection.HTTP_UNAUTHORIZED, exception.getMessage());
        } catch (AccessDeniedException exception) {
            sendError(exchange, HttpURLConnection.HTTP_FORBIDDEN, exception.getMessage());
        } catch (EntityNotFoundException exception) {
            sendError(exchange, HttpURLConnection.HTTP_NOT_FOUND, exception.getMessage());
        } catch (Exception exception) {
            LOGGER.error("Error handling {} {}", exchange.getRequestMethod(), exchange.getRequestURI().getPath(), exception);
            sendError(exchange, HttpURLConnection.HTTP_INTERNAL_ERROR, "Внутренняя ошибка сервера");
        }
    }

    // Здесь наследник разбирает метод и путь запроса и вызывает сервис. Ошибки он не ловит: их поймает handle()
    protected abstract void handleRequest(HttpExchange exchange) throws IOException;

    protected String readBody(HttpExchange exchange) throws IOException {
        return new String(exchange.getRequestBody().readAllBytes(), StandardCharsets.UTF_8);
    }

    // Превращает JSON из тела запроса в объект. Пустое тело и битый JSON дают ValidationException (ответ 400)
    protected <T> T parseJson(Gson gson, String body, Class<T> type) {
        T result;
        try {
            result = gson.fromJson(body, type);
        } catch (JsonParseException exception) {
            throw new ValidationException("Некорректные данные в запросе");
        }
        if (result == null) {
            throw new ValidationException("Тело запроса пустое");
        }
        return result;
    }

    protected JsonObject parseJsonObject(Gson gson, String body) {
        return parseJson(gson, body, JsonObject.class);
    }

    // Возвращает поле JSON или сообщает пользователю, какое поле не заполнено
    protected JsonElement requireField(JsonObject json, String field, String label) {
        JsonElement element = json.get(field);
        if (element == null || element.isJsonNull()) {
            throw new ValidationException("Не заполнено поле: " + label);
        }
        return element;
    }

    protected String requireString(JsonObject json, String field, String label) {
        try {
            return requireField(json, field, label).getAsString();
        } catch (IllegalStateException | UnsupportedOperationException exception) {
            throw new ValidationException("Некорректное значение поля: " + label);
        }
    }

    // Токен сессии лежит в cookie: "Cookie: SESSION=abc; другие=..."
    protected String readSessionToken(HttpExchange exchange) {
        List<String> cookieHeaders = exchange.getRequestHeaders().get("Cookie");
        if (cookieHeaders == null) {
            return null;
        }
        for (String header : cookieHeaders) {
            for (String part : header.split(";")) {
                String[] nameAndValue = part.trim().split("=", 2);
                if (nameAndValue.length == 2 && SESSION_COOKIE_NAME.equals(nameAndValue[0])) {
                    return nameAndValue[1];
                }
            }
        }
        return null;
    }

    // true для адреса вида /api/owners или /api/owners/ (без ID в конце)
    protected boolean isCollectionPath(String path, String basePath) {
        return path.equals(basePath) || path.equals(basePath + "/");
    }

    protected int parseIdFromPath(String path) {
        String[] parts = path.split("/");
        try {
            return Integer.parseInt(parts[parts.length - 1]);
        } catch (NumberFormatException exception) {
            throw new ValidationException("Некорректный ID в адресе запроса");
        }
    }

    // Параметры после "?" в адресе: /api/apartments?rooms=2&address=%D0%BB -> {rooms=2, address=л}
    protected Map<String, String> parseQueryParams(HttpExchange exchange) {
        Map<String, String> params = new HashMap<>();
        String rawQuery = exchange.getRequestURI().getRawQuery();
        if (rawQuery == null || rawQuery.isEmpty()) {
            return params;
        }
        try {
            for (String pair : rawQuery.split("&")) {
                if (pair.isEmpty()) {
                    continue;
                }
                int separator = pair.indexOf('=');
                String key = separator < 0 ? pair : pair.substring(0, separator);
                String value = separator < 0 ? "" : pair.substring(separator + 1);
                params.put(URLDecoder.decode(key, StandardCharsets.UTF_8), URLDecoder.decode(value, StandardCharsets.UTF_8));
            }
        } catch (IllegalArgumentException exception) {
            throw new ValidationException("Некорректные параметры в адресе запроса");
        }
        return params;
    }

    // Пустой параметр считается незаданным (null)
    protected Integer parseOptionalInt(String value, String label) {
        if (value == null || value.isBlank()) {
            return null;
        }
        try {
            return Integer.valueOf(value.trim());
        } catch (NumberFormatException exception) {
            throw new ValidationException("Параметр «" + label + "» должен быть целым числом");
        }
    }

    protected BigDecimal parseOptionalDecimal(String value, String label) {
        if (value == null || value.isBlank()) {
            return null;
        }
        try {
            return new BigDecimal(value.trim());
        } catch (NumberFormatException exception) {
            throw new ValidationException("Параметр «" + label + "» должен быть числом");
        }
    }

    protected <E extends Enum<E>> E parseOptionalEnum(String value, Class<E> enumType, String label) {
        if (value == null || value.isBlank()) {
            return null;
        }
        try {
            return Enum.valueOf(enumType, value.trim().toUpperCase(Locale.ROOT));
        } catch (IllegalArgumentException exception) {
            throw new ValidationException("Недопустимое значение параметра «" + label + "»");
        }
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
