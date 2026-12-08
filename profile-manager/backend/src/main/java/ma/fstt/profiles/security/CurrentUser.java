package ma.fstt.profiles.security;

import org.springframework.security.core.context.SecurityContextHolder;

public final class CurrentUser {
    private CurrentUser() {}

    public static String username() {
        return SecurityContextHolder.getContext().getAuthentication().getName();
    }
}
