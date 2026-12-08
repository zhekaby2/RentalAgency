package app;

import config.ApplicationConfig;
import dao.ApartmentDao;
import dao.ContractDao;
import dao.OwnerDao;
import dao.ReportDao;
import dao.UserDao;
import dao.impl.JdbcApartmentDao;
import dao.impl.JdbcContractDao;
import dao.impl.JdbcOwnerDao;
import dao.impl.JdbcReportDao;
import dao.impl.JdbcUserDao;
import db.DatabaseInitializer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import service.ApartmentService;
import service.AuthService;
import service.ContractService;
import service.OwnerService;
import service.ReportService;
import service.TariffCalculator;
import service.impl.ApartmentServiceImpl;
import service.impl.AuthServiceImpl;
import service.impl.ContractServiceImpl;
import service.impl.OwnerServiceImpl;
import service.impl.ReportServiceImpl;
import service.export.CsvExporter;
import service.security.PasswordHasher;
import web.WebServer;

public class Main {
    private static final Logger LOGGER = LoggerFactory.getLogger(Main.class);


    public static void main(String[] args) {
        DatabaseInitializer.init();

        // Собираем зависимости (ручной DI): сначала DAO, потом сервисы, которым они нужны
        ApartmentDao apartmentDao = new JdbcApartmentDao();
        ContractDao contractDao = new JdbcContractDao();
        OwnerDao ownerDao = new JdbcOwnerDao();
        UserDao userDao = new JdbcUserDao();
        ReportDao reportDao = new JdbcReportDao();
        TariffCalculator tariffCalculator = new TariffCalculator();
        PasswordHasher passwordHasher = new PasswordHasher();
        CsvExporter csvExporter = new CsvExporter();

        ApartmentService apartmentService = new ApartmentServiceImpl(apartmentDao, contractDao, ownerDao);
        ContractService contractService = new ContractServiceImpl(contractDao, apartmentDao, tariffCalculator);
        OwnerService ownerService = new OwnerServiceImpl(ownerDao, apartmentDao);
        AuthService authService = new AuthServiceImpl(userDao, passwordHasher);
        ReportService reportService = new ReportServiceImpl(reportDao, csvExporter);

        // При первом запуске (таблица пользователей пуста) создаём тестовые учётные записи из README
        new DefaultUsersInitializer(authService).createIfAbsent();

        // Создаем и запускаем веб-сервер
        WebServer webServer = new WebServer(ApplicationConfig.getServerPort(), apartmentService, contractService, ownerService, authService, reportService);

        try {
            webServer.start();
            LOGGER.info("Application started successfully.");
        } catch (Exception exception) {
            LOGGER.error("Failed to start application", exception);
        }
    }
}
