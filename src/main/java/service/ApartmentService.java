package service;

import model.Apartment;
import java.util.List;
import java.util.Optional;

public interface ApartmentService {
    void createApartment(Apartment apartment);
    Optional<Apartment> getApartmentById(int id);
    List<Apartment> getAllApartments();
    void updateApartment(Apartment apartment);
    void deleteApartment(int id);
}