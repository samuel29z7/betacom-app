package betacom.items.dto;

import lombok.Builder;

import java.time.Instant;
import java.util.UUID;

@Builder
public record ItemResponseDto(
    UUID id,
    String title,
    String content,
    Integer version,
    Boolean deleted,
    Instant createdAt,
    Instant updatedAt
) {
}
