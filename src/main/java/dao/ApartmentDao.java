package dao;

import dto.ApartmentFilter;
import model.Apartment;
import java.util.List;
import java.util.Optional;

public interface ApartmentDao {
    void create(Apartment apartment);
    Optional<Apartment> findById(int id);
    List<Apartment> search(ApartmentFilter filter);
    void update(Apartment apartment);
    void delete(int id);
    boolean existsByOwnerId(int ownerId);
}
