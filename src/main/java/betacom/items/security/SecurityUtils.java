package betacom.items.security;

import org.springframework.security.core.context.SecurityContextHolder;

import java.util.UUID;

public class SecurityUtils {
    public static UUID getCurrentUserId() {
        return UUID.fromString(
            SecurityContextHolder.getContext().getAuthentication().getName()
        );
    }
}