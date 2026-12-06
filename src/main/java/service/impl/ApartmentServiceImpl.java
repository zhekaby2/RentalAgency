package service.impl;

import dao.ApartmentDao;
import dao.ContractDao;
import exception.ValidationException;
import model.Apartment;
import model.ApartmentStatus;
import service.ApartmentService;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

public class ApartmentServiceImpl implements ApartmentService {
    private static final int MIN_ROOMS = 1;
    private static final int MAX_ROOMS = 20;
    private static final int MAX_ADDRESS_LENGTH = 200;
    private static final BigDecimal MAX_PRICE_PER_DAY = new BigDecimal("100000");

    private final ApartmentDao apartmentDao;
    private final ContractDao contractDao;

    // Внедрение зависимостей через конструктор (Dependency Injection)
    public ApartmentServiceImpl(ApartmentDao apartmentDao, ContractDao contractDao) {
        this.apartmentDao = apartmentDao;
        this.contractDao = contractDao;
    }

    @Override
    public void createApartment(Apartment apartment) {
        // Новая квартира всегда свободна, статус не берём из запроса клиента
        apartment.setStatus(ApartmentStatus.FREE);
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
        if (contractDao.existsByApartmentId(id)) {
            throw new ValidationException("Нельзя удалить квартиру: по ней есть договоры");
        }
        apartmentDao.delete(id);
    }

    // Бизнес-логика: валидация данных
    private void validateApartment(Apartment apartment) {
        if (apartment.getOwnerId() < 1) {
            throw new ValidationException("Не указан хозяин квартиры");
        }
        String address = apartment.getAddress();
        if (address == null || address.trim().isEmpty()) {
            throw new ValidationException("Адрес квартиры не может быть пустым");
        }
        if (address.length() > MAX_ADDRESS_LENGTH) {
            throw new ValidationException("Адрес не должен быть длиннее " + MAX_ADDRESS_LENGTH + " символов");
        }
        if (apartment.getRooms() < MIN_ROOMS || apartment.getRooms() > MAX_ROOMS) {
            throw new ValidationException("Количество комнат должно быть от " + MIN_ROOMS + " до " + MAX_ROOMS);
        }
        BigDecimal price = apartment.getPricePerDay();
        if (price == null || price.compareTo(BigDecimal.ZERO) <= 0) {
            throw new ValidationException("Цена за сутки должна быть положительной");
        }
        if (price.compareTo(MAX_PRICE_PER_DAY) > 0) {
            throw new ValidationException("Цена за сутки не должна превышать " + MAX_PRICE_PER_DAY);
        }
    }
}
