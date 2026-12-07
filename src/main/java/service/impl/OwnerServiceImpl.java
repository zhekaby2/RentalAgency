package service.impl;

import dao.ApartmentDao;
import dao.OwnerDao;
import exception.EntityNotFoundException;
import exception.ValidationException;
import model.Owner;
import service.OwnerService;
import service.validation.InputValidator;

import java.util.List;

public class OwnerServiceImpl implements OwnerService {
    private final OwnerDao ownerDao;
    private final ApartmentDao apartmentDao;

    public OwnerServiceImpl(OwnerDao ownerDao, ApartmentDao apartmentDao) {
        this.ownerDao = ownerDao;
        this.apartmentDao = apartmentDao;
    }

    @Override
    public void createOwner(Owner owner) {
        validateOwner(owner);
        ownerDao.create(owner);
    }

    @Override
    public Owner getOwnerById(int id) {
        return ownerDao.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Хозяин с ID " + id + " не найден"));
    }

    @Override
    public List<Owner> getAllOwners() {
        return ownerDao.findAll();
    }

    @Override
    public void updateOwner(Owner owner) {
        getOwnerById(owner.getId()); // если такого хозяина нет, здесь вылетит EntityNotFoundException
        validateOwner(owner);
        ownerDao.update(owner);
    }

    @Override
    public void deleteOwner(int id) {
        getOwnerById(id);
        if (apartmentDao.existsByOwnerId(id)) {
            throw new ValidationException("Нельзя удалить хозяина: за ним числятся квартиры");
        }
        ownerDao.delete(id);
    }

    private void validateOwner(Owner owner) {
        owner.setFullName(InputValidator.requirePersonName(owner.getFullName(), "ФИО хозяина"));
        owner.setPhone(InputValidator.requirePhone(owner.getPhone()));
    }
}
