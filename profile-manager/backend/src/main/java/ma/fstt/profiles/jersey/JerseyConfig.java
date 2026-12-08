package ma.fstt.profiles.jersey;

import org.glassfish.jersey.server.ResourceConfig;
import org.springframework.stereotype.Component;

/** Registers the JAX-RS resources. Base path (/api) comes from spring.jersey.application-path. */
@Component
public class JerseyConfig extends ResourceConfig {
    public JerseyConfig() {
        register(AuthResource.class);
        register(ProfileResource.class);
        register(RoleResource.class);
        register(ApiExceptionMapper.class);
    }
}
