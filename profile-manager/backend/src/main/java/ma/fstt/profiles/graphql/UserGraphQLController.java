package ma.fstt.profiles.graphql;

import ma.fstt.profiles.dto.UserCreateRequest;
import ma.fstt.profiles.dto.UserUpdateRequest;
import ma.fstt.profiles.entity.AppUser;
import ma.fstt.profiles.security.CurrentUser;
import ma.fstt.profiles.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.graphql.data.method.annotation.Argument;
import org.springframework.graphql.data.method.annotation.MutationMapping;
import org.springframework.graphql.data.method.annotation.QueryMapping;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;

import java.util.List;

/** User management exposed through GraphQL (endpoint: POST /graphql). */
@Controller
public class UserGraphQLController {

    @Autowired
    private UserService userService;

    @QueryMapping
    @PreAuthorize("hasAuthority('USER_READ')")
    public List<AppUser> users() {
        return userService.findAll();
    }

    @QueryMapping
    @PreAuthorize("hasAuthority('USER_READ')")
    public AppUser user(@Argument Long id) {
        return userService.findById(id);
    }

    @QueryMapping
    public AppUser me() {
        return userService.findByUsername(CurrentUser.username());
    }

    @MutationMapping
    @PreAuthorize("hasAuthority('USER_WRITE')")
    public AppUser createUser(@Argument UserCreateRequest input) {
        return userService.create(input);
    }

    @MutationMapping
    @PreAuthorize("hasAuthority('USER_WRITE')")
    public AppUser updateUser(@Argument Long id, @Argument UserUpdateRequest input) {
        return userService.update(id, input);
    }

    @MutationMapping
    @PreAuthorize("hasAuthority('USER_WRITE')")
    public AppUser setUserEnabled(@Argument Long id, @Argument boolean enabled) {
        return userService.setEnabled(id, enabled);
    }

    @MutationMapping
    @PreAuthorize("hasAuthority('USER_WRITE')")
    public AppUser assignRoles(@Argument Long id, @Argument List<String> roles) {
        return userService.assignRoles(id, roles);
    }

    @MutationMapping
    @PreAuthorize("hasAuthority('USER_DELETE')")
    public boolean deleteUser(@Argument Long id) {
        userService.delete(id);
        return true;
    }
}
