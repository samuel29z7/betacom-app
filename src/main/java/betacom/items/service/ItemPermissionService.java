package betacom.items.service;

import betacom.items.dto.ShareItemResponseDto;
import betacom.items.dto.ShareResultDto;
import betacom.items.model.Item;
import betacom.items.model.ItemPermission;
import betacom.items.repository.ItemPermissionRepository;
import betacom.items.repository.ItemRepository;
import betacom.items.repository.UserRepository;
import betacom.items.security.SecurityUtils;
import jakarta.persistence.EntityNotFoundException;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicBoolean;

@Service
@RequiredArgsConstructor
public class ItemPermissionService {
    private final ItemRepository itemRepository;
    private final ItemPermissionRepository itemPermissionRepository;

    @Transactional
    public ShareResultDto shareItem(UUID itemId, UUID targetUserId, ItemPermission.Role role) {
        Item item = itemRepository.findById(itemId)
            .orElseThrow(() -> new EntityNotFoundException("Item not found"));

        UUID currentUserId = SecurityUtils.getCurrentUserId();

        if (!item.getOwner().getId().equals(currentUserId)) {
            throw new AccessDeniedException("Only owner can share item");
        }

        if (item.getOwner().getId().equals(targetUserId)) {
            throw new IllegalArgumentException("Cannot share item with yourself");
        }

        AtomicBoolean created = new AtomicBoolean(false);

        ItemPermission permission = itemPermissionRepository
            .findByItemIdAndUserId(itemId, targetUserId)
            .orElseGet(() -> {
                created.set(true);
                return ItemPermission.builder()
                    .item(item)
                    .id(targetUserId)
                    .role(role)
                    .build();
            });

        if (!created.get()) {
            permission.setRole(role);
        }

        itemPermissionRepository.save(permission);

        ShareItemResponseDto shareItemResponseDto = ShareItemResponseDto.builder()
            .itemId(itemId)
            .userId(targetUserId)
            .role(role)
            .grantedAt(Instant.now())
            .build();

        return ShareResultDto.builder()
            .shareItemResponseDto(shareItemResponseDto)
            .created(created.get())
            .build();
    }

    @Transactional
    public void revokeAccess(UUID itemId, UUID targetUserId) {
        Item item = itemRepository.findByIdAndDeletedFalse(itemId)
            .orElseThrow(() -> new EntityNotFoundException("Item not found"));

        UUID currentUserId = SecurityUtils.getCurrentUserId();

        if (!item.getOwner().getId().equals(currentUserId)) {
            throw new AccessDeniedException("Only owner can revoke access");
        }

        ItemPermission permission = itemPermissionRepository
            .findByItemIdAndUserId(itemId, targetUserId)
            .orElseThrow(() -> new EntityNotFoundException("Permission not found"));

        itemPermissionRepository.delete(permission);
    }
}
