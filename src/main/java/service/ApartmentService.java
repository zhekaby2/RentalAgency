package service;

import dto.ApartmentFilter;
import model.Apartment;
import java.util.List;

public interface ApartmentService {
    void createApartment(Apartment apartment);
    Apartment getApartmentById(int id);
    List<Apartment> searchApartments(ApartmentFilter filter);
    void updateApartment(Apartment apartment);
    void deleteApartment(int id);
}
