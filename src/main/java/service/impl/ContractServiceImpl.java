package service.impl;

import dao.ApartmentDao;
import dao.ContractDao;
import exception.ValidationException;
import model.Apartment;
import model.ApartmentStatus;
import model.Contract;
import service.ContractService;

import java.math.BigDecimal;
import java.time.temporal.ChronoUnit;
import java.util.List;

public class ContractServiceImpl implements ContractService {
    private final ContractDao contractDao;
    private final ApartmentDao apartmentDao;

    public ContractServiceImpl(ContractDao contractDao, ApartmentDao apartmentDao) {
        this.contractDao = contractDao;
        this.apartmentDao = apartmentDao;
    }

    @Override
    public void createContract(int apartmentId, String clientName, java.time.LocalDate startDate, java.time.LocalDate endDate) {
        // 1. Валидация
        if (startDate.isAfter(endDate)) {
            throw new ValidationException("Дата начала не может быть позже даты окончания");
        }
        if (clientName == null || clientName.trim().isEmpty()) {
            throw new ValidationException("Имя клиента обязательно");
        }

        // 2. Проверяем квартиру (бизнес-правило: нельзя сдать занятую)
        Apartment apartment = apartmentDao.findById(apartmentId)
                .orElseThrow(() -> new ValidationException("Квартира с таким ID не найдена"));

        if (apartment.getStatus() == ApartmentStatus.RENTED) {
            throw new ValidationException("Эта квартира уже арендована!");
        }

        // 3. Считаем стоимость (BigDecimal * количество дней)
        long days = ChronoUnit.DAYS.between(startDate, endDate);
        if (days == 0) days = 1; // Минимум 1 сутки
        BigDecimal totalPrice = apartment.getPricePerDay().multiply(BigDecimal.valueOf(days));

        // 4. Создаем договор
        Contract contract = new Contract(apartmentId, clientName, startDate, endDate, totalPrice);
        contractDao.create(contract);

        // 5. Меняем статус квартиры на "Арендована"
        apartment.setStatus(ApartmentStatus.RENTED);
        apartmentDao.update(apartment);
    }

    @Override
    public List<Contract> getAllContracts() {
        return contractDao.findAll();
    }

    @Override
    public void deleteContract(int id) {
        contractDao.delete(id);
    }
}