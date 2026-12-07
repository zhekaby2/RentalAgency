package exception;

/**
 * Запрошенная запись не найдена в базе (нет квартиры, хозяина или договора с таким ID).
 * Веб-слой превращает её в HTTP 404.
 */
public class EntityNotFoundException extends RuntimeException {
    public EntityNotFoundException(String message) {
        super(message);
    }
}
