package web;

import com.sun.net.httpserver.HttpServer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import service.ApartmentService;
import service.AuthService;
import service.OwnerService;
import service.ReportService;
import web.handlers.ApartmentHandler;
import web.handlers.AuthHandler;
import web.handlers.OwnerHandler;
import web.handlers.ReportHandler;

import java.io.IOException;
import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.InetSocketAddress;
import java.util.concurrent.Executors;
import service.ContractService;
import web.handlers.ContractHandler;

public class WebServer {
    private static final Logger LOGGER = LoggerFactory.getLogger(WebServer.class);

    private static final int BACKLOG_SIZE = 0;
    private static final int THREAD_POOL_SIZE = 4;
    private static final String API_APARTMENTS_PATH = "/api/apartments";
    private static final String API_OWNERS_PATH = "/api/owners";
    private static final String API_CONTRACTS_PATH = "/api/contracts";
    private static final String API_REPORTS_PATH = "/api/reports";
    private static final String API_AUTH_PATH = "/api/auth";
    private static final String ROOT_PATH = "/";
    private static final String INDEX_HTML_PATH = "static/index.html";
    private static final String CONTENT_TYPE_HTML = "text/html; charset=UTF-8";

    private final int port;
    private final ApartmentService apartmentService;
    private final ContractService contractService;
    private final OwnerService ownerService;
    private final AuthService authService;
    private final ReportService reportService;

    public WebServer(int port, ApartmentService apartmentService, ContractService contractService,
                     OwnerService ownerService, AuthService authService, ReportService reportService) {
        this.port = port;
        this.apartmentService = apartmentService;
        this.contractService = contractService;
        this.ownerService = ownerService;
        this.authService = authService;
        this.reportService = reportService;
    }

    public void start() throws IOException {
        HttpServer server = HttpServer.create(new InetSocketAddress(port), BACKLOG_SIZE);

        server.createContext(API_AUTH_PATH, new AuthHandler(authService));
        server.createContext(API_APARTMENTS_PATH, new ApartmentHandler(apartmentService, authService));
        server.createContext(API_OWNERS_PATH, new OwnerHandler(ownerService, authService));
        server.createContext(API_CONTRACTS_PATH, new ContractHandler(contractService, authService));
        server.createContext(API_REPORTS_PATH, new ReportHandler(reportService, authService));

        server.createContext(ROOT_PATH, exchange -> {
            String path = exchange.getRequestURI().getPath();

            // Защита от запросов вроде /favicon.ico
            if (!ROOT_PATH.equals(path)) {
                exchange.sendResponseHeaders(HttpURLConnection.HTTP_NOT_FOUND, -1);
                exchange.close();
                return;
            }

            try (InputStream inputStream = getClass().getClassLoader().getResourceAsStream(INDEX_HTML_PATH)) {
                if (inputStream == null) {
                    String errorMsg = "index.html not found";
                    exchange.sendResponseHeaders(HttpURLConnection.HTTP_NOT_FOUND, errorMsg.length());
                    exchange.getResponseBody().write(errorMsg.getBytes());
                } else {
                    byte[] response = inputStream.readAllBytes();
                    exchange.getResponseHeaders().add("Content-Type", CONTENT_TYPE_HTML);
                    exchange.sendResponseHeaders(HttpURLConnection.HTTP_OK, response.length);
                    exchange.getResponseBody().write(response);
                }
            } catch (IOException exception) {
                LOGGER.error("Error serving index.html", exception);
                exchange.sendResponseHeaders(HttpURLConnection.HTTP_INTERNAL_ERROR, -1);
            } finally {
                exchange.close();
            }
        });

        server.setExecutor(Executors.newFixedThreadPool(THREAD_POOL_SIZE));
        server.start();
        LOGGER.info("Web server started on port {}", port);
    }
}
