package exception;

/** Пользователь не вошёл в систему или ввёл неверный логин/пароль. Веб-слой превращает её в HTTP 401. */
public class AuthenticationException extends RuntimeException {
    public AuthenticationException(String message) {
        super(message);
    }
}
