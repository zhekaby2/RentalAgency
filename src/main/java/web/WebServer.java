package web;

import com.sun.net.httpserver.HttpServer;
import service.ApartmentService;
import web.handlers.ApartmentHandler;

import java.io.IOException;
import java.net.InetSocketAddress;
import java.util.concurrent.Executors;

public class WebServer {
    private static final int BACKLOG_SIZE = 0;
    private static final int THREAD_POOL_SIZE = 4;
    private static final String API_APARTMENTS_PATH = "/api/apartments";
    private static final String ROOT_PATH = "/";

    private final int port;
    private final ApartmentService apartmentService;

    public WebServer(int port, ApartmentService apartmentService) {
        this.port = port;
        this.apartmentService = apartmentService;
    }

    public void start() throws IOException {
        HttpServer server = HttpServer.create(new InetSocketAddress(port), BACKLOG_SIZE);

        // Регистрируем обработчики путей
        server.createContext(API_APARTMENTS_PATH, new ApartmentHandler(apartmentService));

        // Отдаем статические файлы (HTML, JS) по корневому пути
        server.createContext(ROOT_PATH, exchange -> {
            byte[] response = "Hello! Server is running.".getBytes();
            exchange.sendResponseHeaders(200, response.length);
            exchange.getResponseBody().write(response);
            exchange.close();
        });

        server.setExecutor(Executors.newFixedThreadPool(THREAD_POOL_SIZE));
        server.start();
        System.out.println("Web server started on port " + port);
    }
}