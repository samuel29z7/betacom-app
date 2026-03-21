package betacom.items.dto;

import lombok.Builder;

@Builder
public record UpdateItemRequestDto(
    String title,
    String content,
    Integer version
) {
}
