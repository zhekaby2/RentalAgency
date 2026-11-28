package app;

import dao.OwnerDao;
import dao.impl.JdbcOwnerDao;
import db.DatabaseInitializer;
import model.Owner;

public class Main {
    public static void main(String[] args) {
        // 1. Инициализируем БД (создаем таблицы)
        DatabaseInitializer.init();

        // 2. Создаем DAO (пока напрямую, без DI)
        OwnerDao ownerDao = new JdbcOwnerDao();

        // 3. Тестируем создание
        Owner newOwner = new Owner(0, "Иван Иванов", "+375291234567");
        ownerDao.create(newOwner);
        System.out.println("Хозяин добавлен!");

        // 4. Тестируем чтение всех
        System.out.println("Список хозяев:");
        for (Owner owner : ownerDao.findAll()) {
            System.out.println(owner);
        }
    }
}