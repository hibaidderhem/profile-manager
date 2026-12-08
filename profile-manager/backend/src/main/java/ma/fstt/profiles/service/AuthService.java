package ma.fstt.profiles.service;

import ma.fstt.profiles.dto.LoginRequest;
import ma.fstt.profiles.dto.LoginResponse;
import ma.fstt.profiles.dto.RegisterRequest;
import ma.fstt.profiles.dto.UserDto;

public interface AuthService {
    LoginResponse login(LoginRequest request);
    UserDto register(RegisterRequest request);
}
