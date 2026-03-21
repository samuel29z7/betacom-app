package betacom.items.dto;

import lombok.Builder;

import java.time.Instant;

@Builder
public record ErrorResponseDto(
    String error,
    String message,
    Instant timestamp
) {
}
