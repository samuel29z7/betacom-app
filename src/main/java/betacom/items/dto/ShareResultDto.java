package betacom.items.dto;

import lombok.Builder;

@Builder
public record ShareResultDto(
    ShareItemResponseDto shareItemResponseDto,
    boolean created
) {
}
