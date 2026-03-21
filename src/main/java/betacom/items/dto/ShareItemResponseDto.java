package betacom.items.dto;

import betacom.items.model.ItemPermission;
import lombok.Builder;

import java.time.Instant;
import java.util.UUID;

@Builder
public record ShareItemResponseDto(
    UUID itemId,
    UUID userId,
    ItemPermission.Role role,
    Instant grantedAt
) {}