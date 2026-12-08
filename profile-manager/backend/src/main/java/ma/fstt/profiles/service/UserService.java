package ma.fstt.profiles.service;

import ma.fstt.profiles.dto.UserCreateRequest;
import ma.fstt.profiles.dto.UserUpdateRequest;
import ma.fstt.profiles.entity.AppUser;
import java.util.List;

public interface UserService {
    List<AppUser> findAll();
    AppUser findById(Long id);
    AppUser findByUsername(String username);
    AppUser create(UserCreateRequest request);
    AppUser update(Long id, UserUpdateRequest request);
    AppUser setEnabled(Long id, boolean enabled);
    AppUser assignRoles(Long id, List<String> roleNames);
    void delete(Long id);
}
