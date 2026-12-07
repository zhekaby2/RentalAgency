package service;

import model.Owner;
import java.util.List;

public interface OwnerService {
    void createOwner(Owner owner);
    Owner getOwnerById(int id);
    List<Owner> getAllOwners();
    void updateOwner(Owner owner);
    void deleteOwner(int id);
}
