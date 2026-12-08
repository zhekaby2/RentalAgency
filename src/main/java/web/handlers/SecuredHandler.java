package web.handlers;

import com.sun.net.httpserver.HttpExchange;
import dto.AuthenticatedUser;
import exception.AccessDeniedException;
import model.Role;
import service.AuthService;

import java.io.IOException;

/**
 * Обработчик для адресов, доступных только после входа. Перед любым действием проверяет токен сессии:
 * без входа клиент получит 401, а наследник вызывается уже с известным пользователем.
 */
public abstract class SecuredHandler extends BaseHandler {
    private final AuthService authService;

    protected SecuredHandler(AuthService authService) {
        this.authService = authService;
    }

    @Override
    protected final void handleRequest(HttpExchange exchange) throws IOException {
        AuthenticatedUser user = authService.authenticate(readSessionToken(exchange));
        handleSecured(exchange, user);
    }

    protected abstract void handleSecured(HttpExchange exchange, AuthenticatedUser user) throws IOException;

    // Проверка роли в Java-коде: клиент не может обойти её, скрыв кнопку или подделав запрос
    protected void requireAdmin(AuthenticatedUser user) {
        if (user.role() != Role.ADMIN) {
            throw new AccessDeniedException("Недостаточно прав: действие доступно только администратору");
        }
    }
}
