package dao;

import model.User;
import java.util.Optional;

public interface UserDao {
    void create(User user);
    Optional<User> findByUsername(String username);
    boolean existsAny();
}
