package app;

import config.ApplicationConfig;
import dao.ApartmentDao;
import dao.ContractDao;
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



        // Собираем зависимости (ручной DI): сначала DAO, потом сервисы, которым они нужны
        ApartmentDao apartmentDao = new JdbcApartmentDao();
        ContractDao contractDao = new JdbcContractDao();

        ApartmentService apartmentService = new ApartmentServiceImpl(apartmentDao, contractDao);
        ContractService contractService = new ContractServiceImpl(contractDao, apartmentDao);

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
