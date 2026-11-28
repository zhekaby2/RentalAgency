package app;

import dao.impl.JdbcApartmentDao;
import db.DatabaseInitializer;
import exception.ValidationException;
import model.Apartment;
import model.ApartmentStatus;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import service.ApartmentService;
import service.impl.ApartmentServiceImpl;

import java.math.BigDecimal;

public class Main {
    private static final Logger LOGGER = LoggerFactory.getLogger(Main.class);

    public static void main(String[] args) {
        DatabaseInitializer.init();

        // Собираем приложение (ручной DI)
        ApartmentService apartmentService = new ApartmentServiceImpl(new JdbcApartmentDao());

        // Тест 1: Успешное создание
        Apartment apartment = new Apartment();
        apartment.setOwnerId(1);
        apartment.setAddress("г. Минск, ул. Ленина 10");
        apartment.setRooms(2);
        apartment.setPricePerDay(new BigDecimal("50.00"));
        apartment.setStatus(ApartmentStatus.FREE);

        apartmentService.createApartment(apartment);
        LOGGER.info("Apartment created successfully.");

        // Тест 2: Проверка валидации (должно выбросить ошибку)
        try {
            Apartment invalidApartment = new Apartment();
            invalidApartment.setOwnerId(1);
            invalidApartment.setAddress(""); // Пустой адрес
            invalidApartment.setRooms(-1);   // Отрицательные комнаты
            invalidApartment.setPricePerDay(new BigDecimal("-10.00")); // Отрицательная цена

            apartmentService.createApartment(invalidApartment);
        } catch (ValidationException exception) {
            LOGGER.warn("Validation caught: {}", exception.getMessage());
        }

        LOGGER.info("All apartments:");
        for (Apartment a : apartmentService.getAllApartments()) {
            LOGGER.info(a.toString());
        }
    }
}