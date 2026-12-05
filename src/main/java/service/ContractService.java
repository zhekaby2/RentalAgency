package service;

import model.Contract;
import java.time.LocalDate;
import java.util.List;

public interface ContractService {
    void createContract(int apartmentId, String clientName, LocalDate startDate, LocalDate endDate);
    List<Contract> getAllContracts();
    void deleteContract(int id);
}