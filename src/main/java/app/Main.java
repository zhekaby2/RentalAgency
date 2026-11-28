package app;

import dao.ApartmentDao;
import dao.OwnerDao;
import dao.impl.JdbcApartmentDao;
import dao.impl.JdbcOwnerDao;
import db.DatabaseInitializer;
import model.Apartment;
import model.ApartmentStatus;
import model.Owner;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.math.BigDecimal;

public class Main {
    private static final Logger LOGGER = LoggerFactory.getLogger(Main.class);

    public static void main(String[] args) {
        DatabaseInitializer.init();

        OwnerDao ownerDao = new JdbcOwnerDao();
        Owner owner = new Owner();
        owner.setFullName("Иван Иванов");
        owner.setPhone("+375291234567");
        ownerDao.create(owner);
        LOGGER.info("Owner created.");

        ApartmentDao apartmentDao = new JdbcApartmentDao();
        Apartment apartment = new Apartment();
        apartment.setOwnerId(1);
        apartment.setAddress("г. Минск, ул. Ленина 10");
        apartment.setRooms(2);
        apartment.setPricePerDay(new BigDecimal("50.00"));
        apartment.setStatus(ApartmentStatus.FREE);
        apartmentDao.create(apartment);
        LOGGER.info("Apartment created.");

        LOGGER.info("All apartments:");
        for (Apartment a : apartmentDao.findAll()) {
            LOGGER.info(a.toString());
        }
    }
}