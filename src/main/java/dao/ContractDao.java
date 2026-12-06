package dao;

import model.Contract;
import java.util.List;
import java.util.Optional;

public interface ContractDao {
    void create(Contract contract);
    Optional<Contract> findById(int id);
    List<Contract> findAll();
    void delete(int id);
    boolean existsByApartmentId(int apartmentId);
}
