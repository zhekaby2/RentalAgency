package dao;

import model.Contract;
import model.ContractStatus;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface ContractDao {
    void create(Contract contract);
    Optional<Contract> findById(int id);
    List<Contract> findAll();
    void updateStatus(int id, ContractStatus status);
    void delete(int id);
    boolean existsByApartmentId(int apartmentId);
    boolean existsActiveByApartmentId(int apartmentId);
    boolean existsOverlapping(int apartmentId, LocalDate startDate, LocalDate endDate);
}
