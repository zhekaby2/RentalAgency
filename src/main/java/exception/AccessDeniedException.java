package exception;

/** Пользователь вошёл, но его роль не позволяет это действие. Веб-слой превращает её в HTTP 403. */
public class AccessDeniedException extends RuntimeException {
  public AccessDeniedException(String message) {
    super(message);
  }
}
