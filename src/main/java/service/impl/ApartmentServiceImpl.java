package service.impl;

import dao.ApartmentDao;
import dao.ContractDao;
import dao.OwnerDao;
import dto.ApartmentFilter;
import exception.EntityNotFoundException;
import exception.ValidationException;
import model.Apartment;
import model.ApartmentStatus;
import service.ApartmentService;
import service.validation.InputValidator;

import java.math.BigDecimal;
import java.util.List;

public class ApartmentServiceImpl implements ApartmentService {
    private static final int MIN_ROOMS = 1;
    private static final int MAX_ROOMS = 20;
    private static final int MAX_SEARCH_TEXT_LENGTH = 200;
    private static final BigDecimal MAX_PRICE_PER_DAY = new BigDecimal("100000");
    private static final BigDecimal MAX_PRICE_PER_MONTH = new BigDecimal("1000000");

    private final ApartmentDao apartmentDao;
    private final ContractDao contractDao;
    private final OwnerDao ownerDao;

    // Внедрение зависимостей через конструктор (Dependency Injection)
    public ApartmentServiceImpl(ApartmentDao apartmentDao, ContractDao contractDao, OwnerDao ownerDao) {
        this.apartmentDao = apartmentDao;
        this.contractDao = contractDao;
        this.ownerDao = ownerDao;
    }

    @Override
    public void createApartment(Apartment apartment) {
        // Новая квартира всегда свободна, статус не берём из запроса клиента
        apartment.setStatus(ApartmentStatus.FREE);
        validateApartment(apartment);
        apartmentDao.create(apartment);
    }

    @Override
    public Apartment getApartmentById(int id) {
        return apartmentDao.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Квартира с ID " + id + " не найдена"));
    }

    @Override
    public List<Apartment> searchApartments(ApartmentFilter filter) {
        validateFilter(filter);
        return apartmentDao.search(filter);
    }

    @Override
    public void updateApartment(Apartment apartment) {
        Apartment existing = getApartmentById(apartment.getId());
        validateApartment(apartment);
        // Статус меняют только договоры, поэтому берём его из базы, а не из запроса клиента
        apartment.setStatus(existing.getStatus());
        apartmentDao.update(apartment);
    }

    @Override
    public void deleteApartment(int id) {
        getApartmentById(id);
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
        if (ownerDao.findById(apartment.getOwnerId()).isEmpty()) {
            throw new EntityNotFoundException("Хозяин с ID " + apartment.getOwnerId() + " не найден");
        }
        apartment.setAddress(InputValidator.requireAddress(apartment.getAddress()));
        if (apartment.getRooms() < MIN_ROOMS || apartment.getRooms() > MAX_ROOMS) {
            throw new ValidationException("Количество комнат должно быть от " + MIN_ROOMS + " до " + MAX_ROOMS);
        }
        apartment.setPricePerDay(InputValidator.requirePositiveMoney(apartment.getPricePerDay(), MAX_PRICE_PER_DAY, "Цена за сутки"));
        apartment.setPricePerMonth(InputValidator.requirePositiveMoney(apartment.getPricePerMonth(), MAX_PRICE_PER_MONTH, "Цена за месяц"));
    }

    private void validateFilter(ApartmentFilter filter) {
        if (filter.rooms() != null && (filter.rooms() < MIN_ROOMS || filter.rooms() > MAX_ROOMS)) {
            throw new ValidationException("Количество комнат в фильтре должно быть от " + MIN_ROOMS + " до " + MAX_ROOMS);
        }
        if (filter.minPrice() != null && filter.minPrice().signum() < 0) {
            throw new ValidationException("Минимальная цена не может быть отрицательной");
        }
        if (filter.maxPrice() != null && filter.maxPrice().signum() < 0) {
            throw new ValidationException("Максимальная цена не может быть отрицательной");
        }
        if (filter.minPrice() != null && filter.maxPrice() != null && filter.minPrice().compareTo(filter.maxPrice()) > 0) {
            throw new ValidationException("Минимальная цена не может быть больше максимальной");
        }
        if (filter.address() != null && filter.address().length() > MAX_SEARCH_TEXT_LENGTH) {
            throw new ValidationException("Текст поиска по адресу не должен быть длиннее " + MAX_SEARCH_TEXT_LENGTH + " символов");
        }
    }
}
