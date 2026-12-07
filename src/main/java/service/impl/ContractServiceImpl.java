package service.impl;

import dao.ApartmentDao;
import dao.ContractDao;
import exception.EntityNotFoundException;
import exception.ValidationException;
import model.Apartment;
import model.ApartmentStatus;
import model.Contract;
import service.ContractService;
import service.TariffCalculator;
import service.validation.InputValidator;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

public class ContractServiceImpl implements ContractService {
    private final ContractDao contractDao;
    private final ApartmentDao apartmentDao;
    private final TariffCalculator tariffCalculator;

    public ContractServiceImpl(ContractDao contractDao, ApartmentDao apartmentDao, TariffCalculator tariffCalculator) {
        this.contractDao = contractDao;
        this.apartmentDao = apartmentDao;
        this.tariffCalculator = tariffCalculator;
    }

    @Override
    public void createContract(int apartmentId, String clientName, LocalDate startDate, LocalDate endDate) {
        // 1. Валидация
        if (startDate == null || endDate == null) {
            throw new ValidationException("Не указаны даты аренды");
        }
        if (startDate.isAfter(endDate)) {
            throw new ValidationException("Дата начала не может быть позже даты окончания");
        }
        String validClientName = InputValidator.requirePersonName(clientName, "ФИО клиента");

        // 2. Проверяем квартиру (бизнес-правило: нельзя сдать занятую)
        Apartment apartment = apartmentDao.findById(apartmentId)
                .orElseThrow(() -> new EntityNotFoundException("Квартира с ID " + apartmentId + " не найдена"));

        if (apartment.getStatus() == ApartmentStatus.RENTED) {
            throw new ValidationException("Эта квартира уже арендована!");
        }

        // 3. Считаем стоимость: месяцы по цене за месяц, остаток по цене за сутки
        BigDecimal totalPrice = tariffCalculator.calculate(apartment, startDate, endDate);

        // 4. Создаем договор
        Contract contract = new Contract(apartmentId, validClientName, startDate, endDate, totalPrice);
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
