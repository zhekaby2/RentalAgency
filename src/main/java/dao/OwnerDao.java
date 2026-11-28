package dao;

import model.Owner;
import java.util.List;

public interface OwnerDao {
    void create(Owner owner);
    Owner findById(int id);
    List<Owner> findAll();
    void update(Owner owner);
    void delete(int id);
}