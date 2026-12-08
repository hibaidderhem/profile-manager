package ma.fstt.profiles.dto;

import ma.fstt.profiles.entity.Permission;
import ma.fstt.profiles.entity.Role;
import java.util.List;

public record RoleDto(Long id, String name, String description, List<String> permissions) {
    public static RoleDto from(Role r) {
        return new RoleDto(r.getId(), r.getName(), r.getDescription(),
                r.getPermissions().stream().map(Permission::getName).sorted().toList());
    }
}
