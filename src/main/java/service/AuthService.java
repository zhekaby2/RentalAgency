package service;

import dto.AuthenticatedUser;
import dto.LoginResult;
import model.Role;

public interface AuthService {
    LoginResult login(String username, String password);
    AuthenticatedUser authenticate(String sessionToken);
    void logout(String sessionToken);
    void registerUser(String username, String password, Role role);
    boolean hasUsers();
}
