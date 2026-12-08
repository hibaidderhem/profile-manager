package ma.fstt.profiles.jersey;

import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import ma.fstt.profiles.dto.RoleDto;
import ma.fstt.profiles.dto.RoleRequest;
import ma.fstt.profiles.entity.Permission;
import ma.fstt.profiles.service.RoleService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.List;

/** ADMIN only (see SecurityConfig): list / create / delete roles, list permissions. */
@Component
@Path("/roles")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class RoleResource {

    @Autowired
    private RoleService roleService;

    @GET
    public List<RoleDto> all() {
        return roleService.findAll().stream().map(RoleDto::from).toList();
    }

    @GET
    @Path("/permissions")
    public List<String> permissions() {
        return roleService.findAllPermissions().stream().map(Permission::getName).sorted().toList();
    }

    @POST
    public Response create(RoleRequest request) {
        return Response.status(Response.Status.CREATED).entity(RoleDto.from(roleService.create(request))).build();
    }

    @DELETE
    @Path("/{id}")
    public Response delete(@PathParam("id") Long id) {
        roleService.delete(id);
        return Response.noContent().build();
    }
}
