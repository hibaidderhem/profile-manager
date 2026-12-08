package ma.fstt.profiles.jersey;

import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import ma.fstt.profiles.dto.LoginRequest;
import ma.fstt.profiles.dto.LoginResponse;
import ma.fstt.profiles.dto.RegisterRequest;
import ma.fstt.profiles.dto.UserDto;
import ma.fstt.profiles.security.CurrentUser;
import ma.fstt.profiles.service.AuthService;
import ma.fstt.profiles.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

/** POST /api/auth/login | POST /api/auth/register | GET /api/auth/me */
@Component
@Path("/auth")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class AuthResource {

    @Autowired
    private AuthService authService;

    @Autowired
    private UserService userService;

    @POST
    @Path("/login")
    public LoginResponse login(LoginRequest request) {
        return authService.login(request);
    }

    @POST
    @Path("/register")
    public Response register(RegisterRequest request) {
        UserDto created = authService.register(request);
        return Response.status(Response.Status.CREATED).entity(created).build();
    }

    @GET
    @Path("/me")
    public UserDto me() {
        return UserDto.from(userService.findByUsername(CurrentUser.username()));
    }
}
