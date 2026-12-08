package web.handlers;

import com.google.gson.Gson;
import com.sun.net.httpserver.HttpExchange;
import dto.ApartmentFilter;
import dto.ApartmentSort;
import dto.AuthenticatedUser;
import model.Apartment;
import model.ApartmentStatus;
import service.ApartmentService;
import service.AuthService;

import java.io.IOException;
import java.net.HttpURLConnection;
import java.util.List;
import java.util.Map;

public class ApartmentHandler extends SecuredHandler {
    private static final String BASE_PATH = "/api/apartments";

    private final ApartmentService apartmentService;
    private final Gson gson;

    public ApartmentHandler(ApartmentService apartmentService, AuthService authService) {
        super(authService);
        this.apartmentService = apartmentService;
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
            ApartmentFilter filter = parseFilter(parseQueryParams(exchange));
            List<Apartment> apartments = apartmentService.searchApartments(filter);
            sendJson(exchange, HttpURLConnection.HTTP_OK, gson.toJson(apartments));
        } else {
            Apartment apartment = apartmentService.getApartmentById(parseIdFromPath(path));
            sendJson(exchange, HttpURLConnection.HTTP_OK, gson.toJson(apartment));
        }
    }

    private void handlePost(HttpExchange exchange) throws IOException {
        Apartment apartment = parseJson(gson, readBody(exchange), Apartment.class);
        apartmentService.createApartment(apartment);
        sendJson(exchange, HttpURLConnection.HTTP_CREATED, "{\"message\":\"Created\"}");
    }

    private void handlePut(HttpExchange exchange, String path) throws IOException {
        int id = parseIdFromPath(path);
        Apartment apartment = parseJson(gson, readBody(exchange), Apartment.class);
        apartment.setId(id); // ID берём из адреса, а не из тела запроса
        apartmentService.updateApartment(apartment);
        sendJson(exchange, HttpURLConnection.HTTP_OK, "{\"message\":\"Updated\"}");
    }

    private void handleDelete(HttpExchange exchange, String path) throws IOException {
        int id = parseIdFromPath(path);
        apartmentService.deleteApartment(id);
        sendJson(exchange, HttpURLConnection.HTTP_OK, "{\"message\":\"Deleted\"}");
    }

    // Собирает объект фильтра из параметров адреса: ?status=FREE&rooms=2&minPrice=50&maxPrice=120&address=ленина&sort=PRICE_ASC
    private ApartmentFilter parseFilter(Map<String, String> params) {
        return new ApartmentFilter(
                parseOptionalEnum(params.get("status"), ApartmentStatus.class, "status"),
                parseOptionalInt(params.get("rooms"), "rooms"),
                parseOptionalDecimal(params.get("minPrice"), "minPrice"),
                parseOptionalDecimal(params.get("maxPrice"), "maxPrice"),
                params.get("address"),
                parseOptionalEnum(params.get("sort"), ApartmentSort.class, "sort"));
    }
}
