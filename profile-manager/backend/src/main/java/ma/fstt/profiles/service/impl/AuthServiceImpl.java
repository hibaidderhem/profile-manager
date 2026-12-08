package ma.fstt.profiles.service.impl;

import ma.fstt.profiles.dto.*;
import ma.fstt.profiles.entity.AppUser;
import ma.fstt.profiles.exception.ApiException;
import ma.fstt.profiles.security.JwtService;
import ma.fstt.profiles.service.AuthService;
import ma.fstt.profiles.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.DisabledException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class AuthServiceImpl implements AuthService {

    @Autowired
    private AuthenticationManager authenticationManager;

    @Autowired
    private JwtService jwtService;

    @Autowired
    private UserService userService;

    @Override
    public LoginResponse login(LoginRequest request) {
        try {
            Authentication auth = authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(request.username(), request.password()));
            UserDetails details = (UserDetails) auth.getPrincipal();
            AppUser user = userService.findByUsername(details.getUsername());
            return new LoginResponse(jwtService.generateToken(details), "Bearer",
                    jwtService.getExpirationMs(), UserDto.from(user));
        } catch (DisabledException e) {
            throw new ApiException(HttpStatus.FORBIDDEN, "This account is disabled");
        } catch (AuthenticationException e) {
            throw new ApiException(HttpStatus.UNAUTHORIZED, "Invalid username or password");
        }
    }

    @Override
    public UserDto register(RegisterRequest r) {
        // Self-registration always creates a plain USER (never trust roles sent by a client).
        AppUser created = userService.create(new UserCreateRequest(
                r.username(), r.email(), r.password(), List.of("USER"), r.firstName(), r.lastName()));
        return UserDto.from(created);
    }
}
