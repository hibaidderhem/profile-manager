package ma.fstt.profiles.service.impl;

import ma.fstt.profiles.dto.UserCreateRequest;
import ma.fstt.profiles.dto.UserUpdateRequest;
import ma.fstt.profiles.entity.AppUser;
import ma.fstt.profiles.entity.Profile;
import ma.fstt.profiles.entity.Role;
import ma.fstt.profiles.exception.ApiException;
import ma.fstt.profiles.repository.RoleRepository;
import ma.fstt.profiles.repository.UserRepository;
import ma.fstt.profiles.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Service
@Transactional
public class UserServiceImpl implements UserService {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private RoleRepository roleRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Override
    @Transactional(readOnly = true)
    public List<AppUser> findAll() {
        return userRepository.findAll();
    }

    @Override
    @Transactional(readOnly = true)
    public AppUser findById(Long id) {
        return userRepository.findById(id)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "User " + id + " not found"));
    }

    @Override
    @Transactional(readOnly = true)
    public AppUser findByUsername(String username) {
        return userRepository.findByUsername(username)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "User '" + username + "' not found"));
    }

    @Override
    public AppUser create(UserCreateRequest r) {
        if (blank(r.username()) || blank(r.email())) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Username and email are required");
        }
        checkPassword(r.password());
        if (userRepository.existsByUsername(r.username())) {
            throw new ApiException(HttpStatus.CONFLICT, "Username already taken");
        }
        if (userRepository.existsByEmail(r.email())) {
            throw new ApiException(HttpStatus.CONFLICT, "Email already registered");
        }

        AppUser user = new AppUser();
        user.setUsername(r.username().trim());
        user.setEmail(r.email().trim());
        user.setPassword(passwordEncoder.encode(r.password()));   // BCrypt hash

        Profile profile = new Profile();
        profile.setFirstName(r.firstName());
        profile.setLastName(r.lastName());
        user.setProfile(profile);

        List<String> names = (r.roles() == null || r.roles().isEmpty()) ? List.of("USER") : r.roles();
        user.setRoles(resolveRoles(names));
        return userRepository.save(user);
    }

    @Override
    public AppUser update(Long id, UserUpdateRequest r) {
        AppUser user = findById(id);
        if (r.email() != null && !r.email().equals(user.getEmail())) {
            if (userRepository.existsByEmail(r.email())) {
                throw new ApiException(HttpStatus.CONFLICT, "Email already registered");
            }
            user.setEmail(r.email());
        }
        if (r.password() != null && !r.password().isEmpty()) {
            checkPassword(r.password());
            user.setPassword(passwordEncoder.encode(r.password()));
        }
        if (user.getProfile() == null) user.setProfile(new Profile());
        Profile p = user.getProfile();
        if (r.firstName() != null) p.setFirstName(r.firstName());
        if (r.lastName() != null) p.setLastName(r.lastName());
        if (r.phone() != null) p.setPhone(r.phone());
        return userRepository.save(user);
    }

    @Override
    public AppUser setEnabled(Long id, boolean enabled) {
        AppUser user = findById(id);
        user.setEnabled(enabled);
        return userRepository.save(user);
    }

    @Override
    public AppUser assignRoles(Long id, List<String> roleNames) {
        AppUser user = findById(id);
        user.setRoles(resolveRoles(roleNames));
        return userRepository.save(user);
    }

    @Override
    public void delete(Long id) {
        userRepository.delete(findById(id));
    }

    // ---- helpers ----
    private Set<Role> resolveRoles(List<String> names) {
        Set<Role> roles = new HashSet<>();
        for (String n : names) {
            roles.add(roleRepository.findByName(n)
                    .orElseThrow(() -> new ApiException(HttpStatus.BAD_REQUEST, "Unknown role: " + n)));
        }
        return roles;
    }

    private void checkPassword(String pwd) {
        if (pwd == null || pwd.length() < 6) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Password must contain at least 6 characters");
        }
    }

    private boolean blank(String s) {
        return s == null || s.isBlank();
    }
}
