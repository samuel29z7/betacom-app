package betacom.items.dto;

import java.util.UUID;

public record ShareItemRequestDto(
    UUID userId,
    String role
) {
}