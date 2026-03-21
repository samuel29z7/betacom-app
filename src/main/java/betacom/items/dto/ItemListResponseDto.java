package betacom.items.dto;

import lombok.Builder;

import java.time.Instant;
import java.util.UUID;

@Builder
public record ItemListResponseDto(
    UUID id,
    String title,
    String content,
    Integer version,
    UUID ownerId,
    String myRole,
    Instant updatedAt
) {
}
