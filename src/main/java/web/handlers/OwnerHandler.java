package web.handlers;

import com.google.gson.Gson;
import com.sun.net.httpserver.HttpExchange;
import dto.AuthenticatedUser;
import model.Owner;
import service.AuthService;
import service.OwnerService;

import java.io.IOException;
import java.net.HttpURLConnection;
import java.util.List;

public class OwnerHandler extends SecuredHandler {
    private static final String BASE_PATH = "/api/owners";

    private final OwnerService ownerService;
    private final Gson gson;

    public OwnerHandler(OwnerService ownerService, AuthService authService) {
        super(authService);
        this.ownerService = ownerService;
        this.gson = new Gson();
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
            handlePut(exchange, path);
        } else if (HTTP_DELETE_METHOD.equalsIgnoreCase(method)) {
            requireAdmin(user);
            handleDelete(exchange, path);
        } else {
            sendError(exchange, HttpURLConnection.HTTP_BAD_METHOD, "Метод не поддерживается");
        }
    }

    private void handleGet(HttpExchange exchange, String path) throws IOException {
        if (isCollectionPath(path, BASE_PATH)) {
            List<Owner> owners = ownerService.getAllOwners();
            sendJson(exchange, HttpURLConnection.HTTP_OK, gson.toJson(owners));
        } else {
            Owner owner = ownerService.getOwnerById(parseIdFromPath(path));
            sendJson(exchange, HttpURLConnection.HTTP_OK, gson.toJson(owner));
        }
    }

    private void handlePost(HttpExchange exchange) throws IOException {
        Owner owner = parseJson(gson, readBody(exchange), Owner.class);
        ownerService.createOwner(owner);
        sendJson(exchange, HttpURLConnection.HTTP_CREATED, "{\"message\":\"Created\"}");
    }

    private void handlePut(HttpExchange exchange, String path) throws IOException {
        int id = parseIdFromPath(path);
        Owner owner = parseJson(gson, readBody(exchange), Owner.class);
        owner.setId(id); // ID берём из адреса, а не из тела запроса
        ownerService.updateOwner(owner);
        sendJson(exchange, HttpURLConnection.HTTP_OK, "{\"message\":\"Updated\"}");
    }

    private void handleDelete(HttpExchange exchange, String path) throws IOException {
        ownerService.deleteOwner(parseIdFromPath(path));
        sendJson(exchange, HttpURLConnection.HTTP_OK, "{\"message\":\"Deleted\"}");
    }
}
