package service;

import model.Contract;
import model.ContractStatus;

import java.time.LocalDate;
import java.util.List;

public interface ContractService {
    void createContract(int apartmentId, String clientName, LocalDate startDate, LocalDate endDate);
    List<Contract> getAllContracts();
    void changeStatus(int id, ContractStatus newStatus);
    void deleteContract(int id);
}
