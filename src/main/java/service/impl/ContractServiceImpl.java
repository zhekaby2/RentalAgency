package service.impl;

import dao.ApartmentDao;
import dao.ContractDao;
import exception.EntityNotFoundException;
import exception.ValidationException;
import model.Apartment;
import model.ApartmentStatus;
import model.Contract;
import model.ContractStatus;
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
        if (!endDate.isAfter(startDate)) {
            throw new ValidationException("Дата окончания должна быть позже даты начала");
        }
        String validClientName = InputValidator.requirePersonName(clientName, "ФИО клиента");

        // 2. Квартира должна существовать
        Apartment apartment = apartmentDao.findById(apartmentId)
                .orElseThrow(() -> new EntityNotFoundException("Квартира с ID " + apartmentId + " не найдена"));

        // 3. Бизнес-правило: периоды действующих договоров одной квартиры не пересекаются.
        // Договор может начаться в день, когда предыдущий заканчивается (дата окончания не занята)
        if (contractDao.existsOverlapping(apartmentId, startDate, endDate)) {
            throw new ValidationException("Квартира уже занята на выбранные даты");
        }

        // 4. Считаем стоимость: месяцы по цене за месяц, остаток по цене за сутки
        BigDecimal totalPrice = tariffCalculator.calculate(apartment, startDate, endDate);

        // 5. Создаем договор в статусе "Действует"
        Contract contract = new Contract(apartmentId, validClientName, startDate, endDate, totalPrice, ContractStatus.ACTIVE);
        contractDao.create(contract);

        // 6. Статус квартиры: есть действующий договор
        apartment.setStatus(ApartmentStatus.RENTED);
        apartmentDao.update(apartment);
    }

    @Override
    public List<Contract> getAllContracts() {
        return contractDao.findAll();
    }

    @Override
    public void changeStatus(int id, ContractStatus newStatus) {
        Contract contract = getContractById(id);
        if (newStatus == null) {
            throw new ValidationException("Не указан новый статус договора");
        }
        if (!contract.getStatus().canTransitionTo(newStatus)) {
            throw new ValidationException("Нельзя перевести договор из статуса «" + contract.getStatus().getLabel()
                    + "» в статус «" + newStatus.getLabel() + "»");
        }

        contractDao.updateStatus(id, newStatus);
        releaseApartmentIfNoActiveContracts(contract.getApartmentId());
    }

    @Override
    public void deleteContract(int id) {
        Contract contract = getContractById(id);
        if (contract.getStatus() == ContractStatus.ACTIVE) {
            throw new ValidationException("Нельзя удалить действующий договор: сначала завершите или отмените его");
        }
        contractDao.delete(id);
    }

    private Contract getContractById(int id) {
        return contractDao.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Договор с ID " + id + " не найден"));
    }

    // Если у квартиры не осталось действующих договоров, она снова свободна
    private void releaseApartmentIfNoActiveContracts(int apartmentId) {
        if (contractDao.existsActiveByApartmentId(apartmentId)) {
            return;
        }
        apartmentDao.findById(apartmentId).ifPresent(apartment -> {
            apartment.setStatus(ApartmentStatus.FREE);
            apartmentDao.update(apartment);
        });
    }
}
