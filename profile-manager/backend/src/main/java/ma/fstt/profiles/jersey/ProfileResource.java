package ma.fstt.profiles.jersey;

import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import ma.fstt.profiles.dto.ProfileDto;
import ma.fstt.profiles.dto.ProfileUpdateRequest;
import ma.fstt.profiles.security.CurrentUser;
import ma.fstt.profiles.service.ProfileService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * GET /api/profiles       -> all profiles (ADMIN / MANAGER, see SecurityConfig)
 * GET /api/profiles/me    -> my profile
 * PUT /api/profiles/me    -> update my profile
 */
@Component
@Path("/profiles")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class ProfileResource {

    @Autowired
    private ProfileService profileService;

    @GET
    public List<ProfileDto> all() {
        return profileService.findAll().stream().map(ProfileDto::from).toList();
    }

    @GET
    @Path("/me")
    public ProfileDto mine() {
        return ProfileDto.from(profileService.findByUsername(CurrentUser.username()));
    }

    @PUT
    @Path("/me")
    public ProfileDto updateMine(ProfileUpdateRequest request) {
        return ProfileDto.from(profileService.updateByUsername(CurrentUser.username(), request));
    }
}
