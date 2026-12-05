package app;

import config.ApplicationConfig;
import dao.impl.JdbcApartmentDao;
import dao.impl.JdbcContractDao;
import db.DatabaseInitializer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import service.ApartmentService;
import service.ContractService;
import service.impl.ApartmentServiceImpl;
import service.impl.ContractServiceImpl;
import web.WebServer;

public class Main {
    private static final Logger LOGGER = LoggerFactory.getLogger(Main.class);


    public static void main(String[] args) {
        DatabaseInitializer.init();



        // Собираем зависимости (ручной DI)
        ApartmentService apartmentService = new ApartmentServiceImpl(new JdbcApartmentDao());

        // Создаем сервис договоров
        ContractService contractService = new ContractServiceImpl(new JdbcContractDao(), new JdbcApartmentDao());

        // Создаем и запускаем веб-сервер
        WebServer webServer = new WebServer(ApplicationConfig.getServerPort(), apartmentService, contractService);


        try {
            webServer.start();
            LOGGER.info("Application started successfully.");
        } catch (Exception exception) {
            LOGGER.error("Failed to start application", exception);
        }
    }
}