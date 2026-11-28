package service.impl;

import dao.ApartmentDao;
import exception.ValidationException;
import model.Apartment;
import service.ApartmentService;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

public class ApartmentServiceImpl implements ApartmentService {
    private final ApartmentDao apartmentDao;

    // Внедрение зависимости через конструктор (Dependency Injection)
    public ApartmentServiceImpl(ApartmentDao apartmentDao) {
        this.apartmentDao = apartmentDao;
    }

    @Override
    public void createApartment(Apartment apartment) {
        validateApartment(apartment);
        apartmentDao.create(apartment);
    }

    @Override
    public Optional<Apartment> getApartmentById(int id) {
        return apartmentDao.findById(id);
    }

    @Override
    public List<Apartment> getAllApartments() {
        return apartmentDao.findAll();
    }

    @Override
    public void updateApartment(Apartment apartment) {
        validateApartment(apartment);
        apartmentDao.update(apartment);
    }

    @Override
    public void deleteApartment(int id) {
        apartmentDao.delete(id);
    }

    // Бизнес-логика: валидация данных
    private static final int MIN_ROOMS = 1;

    private void validateApartment(Apartment apartment) {
        if (apartment.getAddress() == null || apartment.getAddress().trim().isEmpty()) {
            throw new ValidationException("Адрес квартиры не может быть пустым");
        }
        if (apartment.getRooms() < MIN_ROOMS) {
            throw new ValidationException("Количество комнат должно быть не менее " + MIN_ROOMS);
        }
        if (apartment.getPricePerDay() == null || apartment.getPricePerDay().compareTo(BigDecimal.ZERO) <= 0) {
            throw new ValidationException("Цена за сутки должна быть положительной");
        }
    }
}