package ma.fstt.profiles.service.impl;

import ma.fstt.profiles.dto.RoleRequest;
import ma.fstt.profiles.entity.Permission;
import ma.fstt.profiles.entity.Role;
import ma.fstt.profiles.exception.ApiException;
import ma.fstt.profiles.repository.PermissionRepository;
import ma.fstt.profiles.repository.RoleRepository;
import ma.fstt.profiles.service.RoleService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Service
@Transactional
public class RoleServiceImpl implements RoleService {

    @Autowired
    private RoleRepository roleRepository;

    @Autowired
    private PermissionRepository permissionRepository;

    @Override
    @Transactional(readOnly = true)
    public List<Role> findAll() {
        return roleRepository.findAll();
    }

    @Override
    @Transactional(readOnly = true)
    public List<Permission> findAllPermissions() {
        return permissionRepository.findAll();
    }

    @Override
    public Role create(RoleRequest r) {
        if (r.name() == null || r.name().isBlank()) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Role name is required");
        }
        String name = r.name().trim().toUpperCase();
        if (roleRepository.existsByName(name)) {
            throw new ApiException(HttpStatus.CONFLICT, "Role already exists");
        }
        Set<Permission> perms = new HashSet<>();
        if (r.permissions() != null) {
            for (String p : r.permissions()) {
                perms.add(permissionRepository.findByName(p)
                        .orElseThrow(() -> new ApiException(HttpStatus.BAD_REQUEST, "Unknown permission: " + p)));
            }
        }
        Role role = new Role(name, r.description());
        role.setPermissions(perms);
        return roleRepository.save(role);
    }

    @Override
    public void delete(Long id) {
        Role role = roleRepository.findById(id)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Role not found"));
        try {
            roleRepository.delete(role);
            roleRepository.flush();
        } catch (DataIntegrityViolationException e) {
            throw new ApiException(HttpStatus.CONFLICT, "Role is still assigned to users");
        }
    }
}
