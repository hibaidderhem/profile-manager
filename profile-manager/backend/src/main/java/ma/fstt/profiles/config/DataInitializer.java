package ma.fstt.profiles.config;

import ma.fstt.profiles.dto.UserCreateRequest;
import ma.fstt.profiles.entity.Permission;
import ma.fstt.profiles.entity.Role;
import ma.fstt.profiles.repository.PermissionRepository;
import ma.fstt.profiles.repository.RoleRepository;
import ma.fstt.profiles.repository.UserRepository;
import ma.fstt.profiles.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.HashMap;
import java.util.Set;

/** Creates default permissions, roles and 2 demo accounts the first time the app starts. */
@Component
public class DataInitializer implements CommandLineRunner {

    @Autowired private PermissionRepository permissionRepository;
    @Autowired private RoleRepository roleRepository;
    @Autowired private UserRepository userRepository;
    @Autowired private UserService userService;

    @Override
    public void run(String... args) {
        Map<String, Permission> perms = new HashMap<>();
        for (String name : List.of("USER_READ", "USER_WRITE", "USER_DELETE", "PROFILE_READ", "PROFILE_WRITE")) {
            perms.put(name, permissionRepository.findByName(name)
                    .orElseGet(() -> permissionRepository.save(new Permission(name))));
        }

        createRole("ADMIN", "Full access", perms, perms.keySet());
        createRole("MANAGER", "Can read users and manage profiles", perms,
                List.of("USER_READ", "PROFILE_READ", "PROFILE_WRITE"));
        createRole("USER", "Can manage his own profile", perms, List.of("PROFILE_READ", "PROFILE_WRITE"));

        if (!userRepository.existsByUsername("admin")) {
            userService.create(new UserCreateRequest("admin", "admin@fstt.ma", "admin123",
                    List.of("ADMIN"), "Admin", "Root"));
        }
        if (!userRepository.existsByUsername("user")) {
            userService.create(new UserCreateRequest("user", "user@fstt.ma", "user123",
                    List.of("USER"), "Demo", "User"));
        }
    }

    private void createRole(String name, String description, Map<String, Permission> all,
                            java.util.Collection<String> permissionNames) {
        if (roleRepository.existsByName(name)) return;
        Role role = new Role(name, description);
        Set<Permission> set = new HashSet<>();
        permissionNames.forEach(p -> set.add(all.get(p)));
        role.setPermissions(set);
        roleRepository.save(role);
    }
}
