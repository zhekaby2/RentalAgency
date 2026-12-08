package service.impl;

import dao.UserDao;
import dto.AuthenticatedUser;
import dto.LoginResult;
import exception.AuthenticationException;
import exception.ValidationException;
import model.Role;
import model.User;
import service.AuthService;
import service.security.PasswordHasher;
import service.validation.InputValidator;

import java.security.SecureRandom;
import java.time.Duration;
import java.time.Instant;
import java.util.Base64;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public class AuthServiceImpl implements AuthService {
    private static final Duration SESSION_LIFETIME = Duration.ofHours(8);
    private static final int TOKEN_LENGTH_BYTES = 32;
    private static final String LOGIN_FAILED_MESSAGE = "Неверный логин или пароль";
    private static final String NOT_LOGGED_IN_MESSAGE = "Требуется вход в систему";

    private final UserDao userDao;
    private final PasswordHasher passwordHasher;
    private final SecureRandom secureRandom = new SecureRandom();

    // Сессии хранятся в памяти сервера: токен -> кто вошёл и до какого времени токен действует.
    // Запросы приходят из разных потоков, поэтому нужна потокобезопасная карта.
    private final Map<String, Session> sessions = new ConcurrentHashMap<>();

    private record Session(AuthenticatedUser user, Instant expiresAt) {}

    public AuthServiceImpl(UserDao userDao, PasswordHasher passwordHasher) {
        this.userDao = userDao;
        this.passwordHasher = passwordHasher;
    }

    @Override
    public LoginResult login(String username, String password) {
        if (username == null || username.isBlank() || password == null || password.isEmpty()) {
            throw new ValidationException("Введите логин и пароль");
        }

        // Одно и то же сообщение для неизвестного логина и неверного пароля: по ответу нельзя узнать, какие логины существуют
        User user = userDao.findByUsername(username.trim())
                .orElseThrow(() -> new AuthenticationException(LOGIN_FAILED_MESSAGE));
        if (!passwordHasher.matches(password, user.getSalt(), user.getPasswordHash())) {
            throw new AuthenticationException(LOGIN_FAILED_MESSAGE);
        }

        AuthenticatedUser authenticatedUser = new AuthenticatedUser(user.getId(), user.getUsername(), user.getRole());
        String token = generateToken();
        sessions.put(token, new Session(authenticatedUser, Instant.now().plus(SESSION_LIFETIME)));
        return new LoginResult(token, authenticatedUser);
    }

    @Override
    public AuthenticatedUser authenticate(String sessionToken) {
        if (sessionToken == null || sessionToken.isBlank()) {
            throw new AuthenticationException(NOT_LOGGED_IN_MESSAGE);
        }
        Session session = sessions.get(sessionToken);
        if (session == null) {
            throw new AuthenticationException(NOT_LOGGED_IN_MESSAGE);
        }
        if (Instant.now().isAfter(session.expiresAt())) {
            sessions.remove(sessionToken);
            throw new AuthenticationException("Сессия истекла, войдите снова");
        }
        return session.user();
    }

    @Override
    public void logout(String sessionToken) {
        if (sessionToken != null) {
            sessions.remove(sessionToken);
        }
    }

    @Override
    public void registerUser(String username, String password, Role role) {
        String validUsername = InputValidator.requireUsername(username);
        String validPassword = InputValidator.requirePassword(password);
        if (role == null) {
            throw new ValidationException("Не указана роль пользователя");
        }
        if (userDao.findByUsername(validUsername).isPresent()) {
            throw new ValidationException("Пользователь с таким логином уже существует");
        }

        String salt = passwordHasher.generateSalt();
        String hash = passwordHasher.hash(validPassword, salt);
        userDao.create(new User(validUsername, hash, salt, role));
    }

    @Override
    public boolean hasUsers() {
        return userDao.existsAny();
    }

    // Случайный токен из 32 байт: угадать его невозможно
    private String generateToken() {
        byte[] bytes = new byte[TOKEN_LENGTH_BYTES];
        secureRandom.nextBytes(bytes);
        return Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
    }
}
