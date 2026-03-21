package betacom.items.dto;

import lombok.Builder;

import java.time.Instant;
import java.util.UUID;

@Builder
public record RegisterResponseDto(
    UUID id,
    String login,
    Instant createdAt
) {
}
