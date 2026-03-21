package betacom.items.dto;

import lombok.Builder;

@Builder
public record LoginResponseDto(
    String token,
    long expiresIn
) {
}
