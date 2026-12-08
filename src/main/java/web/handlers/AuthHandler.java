package web.handlers;

import com.google.gson.Gson;
import com.google.gson.JsonObject;
import com.sun.net.httpserver.HttpExchange;
import dto.AuthenticatedUser;
import dto.LoginResult;
import service.AuthService;

import java.io.IOException;
import java.net.HttpURLConnection;

/** Вход, выход и «кто я». Единственный API, доступный без входа в систему (кроме страницы). */
public class AuthHandler extends BaseHandler {
    private static final String LOGIN_PATH = "/api/auth/login";
    private static final String LOGOUT_PATH = "/api/auth/logout";
    private static final String ME_PATH = "/api/auth/me";

    // HttpOnly: JavaScript не видит cookie, поэтому XSS не сможет украсть токен.
    // SameSite=Strict: браузер не отправляет cookie с запросов с других сайтов.
    private static final String COOKIE_ATTRIBUTES = "; Path=/; HttpOnly; SameSite=Strict";

    private final AuthService authService;
    private final Gson gson;

    public AuthHandler(AuthService authService) {
        this.authService = authService;
        this.gson = new Gson();
    }

    @Override
    protected void handleRequest(HttpExchange exchange) throws IOException {
        String method = exchange.getRequestMethod();
        String path = exchange.getRequestURI().getPath();

        if (LOGIN_PATH.equals(path) && HTTP_POST_METHOD.equalsIgnoreCase(method)) {
            handleLogin(exchange);
        } else if (LOGOUT_PATH.equals(path) && HTTP_POST_METHOD.equalsIgnoreCase(method)) {
            handleLogout(exchange);
        } else if (ME_PATH.equals(path) && HTTP_GET_METHOD.equalsIgnoreCase(method)) {
            handleMe(exchange);
        } else {
            sendError(exchange, HttpURLConnection.HTTP_NOT_FOUND, "Адрес не найден");
        }
    }

    private void handleLogin(HttpExchange exchange) throws IOException {
        JsonObject json = parseJsonObject(gson, readBody(exchange));
        String username = requireString(json, "username", "логин");
        String password = requireString(json, "password", "пароль");

        LoginResult result = authService.login(username, password);
        exchange.getResponseHeaders().add("Set-Cookie", SESSION_COOKIE_NAME + "=" + result.token() + COOKIE_ATTRIBUTES);
        sendJson(exchange, HttpURLConnection.HTTP_OK, gson.toJson(result.user()));
    }

    private void handleLogout(HttpExchange exchange) throws IOException {
        authService.logout(readSessionToken(exchange));
        // Max-Age=0 просит браузер удалить cookie
        exchange.getResponseHeaders().add("Set-Cookie", SESSION_COOKIE_NAME + "=" + COOKIE_ATTRIBUTES + "; Max-Age=0");
        sendJson(exchange, HttpURLConnection.HTTP_OK, "{\"message\":\"Logged out\"}");
    }

    private void handleMe(HttpExchange exchange) throws IOException {
        AuthenticatedUser user = authService.authenticate(readSessionToken(exchange));
        sendJson(exchange, HttpURLConnection.HTTP_OK, gson.toJson(user));
    }
}
