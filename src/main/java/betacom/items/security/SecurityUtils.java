package betacom.items.security;

import org.springframework.security.core.context.SecurityContextHolder;

import java.util.UUID;

public class SecurityUtils {
    public static UUID getCurrentUserId() {
        return UUID.fromString(
            SecurityContextHolder.getContext().getAuthentication().getName()
        );
    }

    public static String getCurrentLogin() {
        var auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || auth.getPrincipal() == null) {
            return "anonymous";
        }

        if (auth.getPrincipal() instanceof String) {
            return (String) auth.getPrincipal();
        }

        return "unknown";
    }
}