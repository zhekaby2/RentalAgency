package app;

import model.Role;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import service.AuthService;

/**
 * Создаёт тестовых пользователей при первом запуске, чтобы в систему можно было войти.
 * Логины и пароли перечислены в README. Пароли в базу попадают только в виде хеша.
 */
public class DefaultUsersInitializer {
    private static final Logger LOGGER = LoggerFactory.getLogger(DefaultUsersInitializer.class);

    private static final String ADMIN_USERNAME = "admin";
    private static final String ADMIN_PASSWORD = "admin12345";
    private static final String MANAGER_USERNAME = "manager";
    private static final String MANAGER_PASSWORD = "manager12345";

    private final AuthService authService;

    public DefaultUsersInitializer(AuthService authService) {
        this.authService = authService;
    }

    public void createIfAbsent() {
        if (authService.hasUsers()) {
            return;
        }
        authService.registerUser(ADMIN_USERNAME, ADMIN_PASSWORD, Role.ADMIN);
        authService.registerUser(MANAGER_USERNAME, MANAGER_PASSWORD, Role.MANAGER);
        LOGGER.info("Default users created (see README for test logins)");
    }
}
