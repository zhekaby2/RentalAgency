package dao;

import model.Apartment;
import java.util.List;
import java.util.Optional;

public interface ApartmentDao {
    void create(Apartment apartment);
    Optional<Apartment> findById(int id);
    List<Apartment> findAll();
    void update(Apartment apartment);
    void delete(int id);
}