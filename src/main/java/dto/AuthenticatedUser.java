package dto;

import model.Role;

/** Кто вошёл в систему. Без пароля, соли и хеша: этот объект можно отправлять клиенту. */
public record AuthenticatedUser(int id, String username, Role role) {
}
