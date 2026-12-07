package app;

import config.ApplicationConfig;
import dao.ApartmentDao;
import dao.ContractDao;
import dao.OwnerDao;
import dao.impl.JdbcApartmentDao;
import dao.impl.JdbcContractDao;
import dao.impl.JdbcOwnerDao;
import db.DatabaseInitializer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import service.ApartmentService;
import service.ContractService;
import service.OwnerService;
import service.TariffCalculator;
import service.impl.ApartmentServiceImpl;
import service.impl.ContractServiceImpl;
import service.impl.OwnerServiceImpl;
import web.WebServer;

public class Main {
    private static final Logger LOGGER = LoggerFactory.getLogger(Main.class);


    public static void main(String[] args) {
        DatabaseInitializer.init();



        // Собираем зависимости (ручной DI): сначала DAO, потом сервисы, которым они нужны
        ApartmentDao apartmentDao = new JdbcApartmentDao();
        ContractDao contractDao = new JdbcContractDao();
        OwnerDao ownerDao = new JdbcOwnerDao();
        TariffCalculator tariffCalculator = new TariffCalculator();

        ApartmentService apartmentService = new ApartmentServiceImpl(apartmentDao, contractDao, ownerDao);
        ContractService contractService = new ContractServiceImpl(contractDao, apartmentDao, tariffCalculator);
        OwnerService ownerService = new OwnerServiceImpl(ownerDao, apartmentDao);

        // Создаем и запускаем веб-сервер
        WebServer webServer = new WebServer(ApplicationConfig.getServerPort(), apartmentService, contractService, ownerService);


        try {
            webServer.start();
            LOGGER.info("Application started successfully.");
        } catch (Exception exception) {
            LOGGER.error("Failed to start application", exception);
        }
    }
}
