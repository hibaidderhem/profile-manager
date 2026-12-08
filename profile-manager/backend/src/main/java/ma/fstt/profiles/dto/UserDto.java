package ma.fstt.profiles.dto;

import ma.fstt.profiles.entity.AppUser;
import ma.fstt.profiles.entity.Permission;
import ma.fstt.profiles.entity.Role;
import java.util.List;

public record UserDto(Long id, String username, String email, boolean enabled,
                      List<String> roles, List<String> permissions, ProfileDto profile) {
    public static UserDto from(AppUser u) {
        List<String> roles = u.getRoles().stream().map(Role::getName).sorted().toList();
        List<String> perms = u.getRoles().stream()
                .flatMap(r -> r.getPermissions().stream())
                .map(Permission::getName).distinct().sorted().toList();
        return new UserDto(u.getId(), u.getUsername(), u.getEmail(), u.isEnabled(), roles, perms,
                u.getProfile() != null ? ProfileDto.from(u.getProfile()) : null);
    }
}
