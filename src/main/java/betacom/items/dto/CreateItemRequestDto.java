package betacom.items.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record CreateItemRequestDto(
    @NotBlank
    @Size(max = 255)
    String title,
    String content
) {
}
