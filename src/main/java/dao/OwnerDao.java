package dao;

import model.Owner;
import java.util.List;
import java.util.Optional;

public interface OwnerDao {
    void create(Owner owner);
    Optional<Owner> findById(int id);
    List<Owner> findAll();
    void update(Owner owner);
    void delete(int id);
}