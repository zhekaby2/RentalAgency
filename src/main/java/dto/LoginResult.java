package dto;

/** Результат успешного входа: токен сессии (уходит в cookie) и данные пользователя. */
public record LoginResult(String token, AuthenticatedUser user) {
}
