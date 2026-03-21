package betacom.items.dto;

import lombok.Builder;

import java.time.Instant;

@Builder
public record ItemRevisionDto(
    Number revision,
    String revisionType,
    Instant timestamp,
    String title,
    String content
) {
}
