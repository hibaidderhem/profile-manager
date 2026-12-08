package ma.fstt.profiles.service;

import ma.fstt.profiles.dto.RoleRequest;
import ma.fstt.profiles.entity.Permission;
import ma.fstt.profiles.entity.Role;
import java.util.List;

public interface RoleService {
    List<Role> findAll();
    List<Permission> findAllPermissions();
    Role create(RoleRequest request);
    void delete(Long id);
}
