package betacom.items.service;

import betacom.items.model.Item;
import betacom.items.model.ItemPermission;
import betacom.items.repository.ItemPermissionRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Service
@RequiredArgsConstructor
public class ItemAuthorizationService {

    private final ItemPermissionRepository itemPermissionRepository;

    public void checkCanView(Item item, UUID userId) {
        if (item.getOwner().getId().equals(userId)) {
            return;
        }

        itemPermissionRepository.findByItemIdAndUserId(item.getId(), userId)
            .orElseThrow(() -> new AccessDeniedException("No access to this item"));
    }

    public void checkCanEdit(Item item, UUID userId) {
        if (item.getOwner().getId().equals(userId)) {
            return;
        }

        ItemPermission permission = itemPermissionRepository
            .findByItemIdAndUserId(item.getId(), userId)
            .orElseThrow(() -> new AccessDeniedException("No access to this item"));

        if (permission.getRole() != ItemPermission.Role.EDITOR) {
            throw new AccessDeniedException("User is not allowed to edit this item");
        }
    }

    public void checkIsOwner(Item item, UUID userId) {
        if (!item.getOwner().getId().equals(userId)) {
            throw new AccessDeniedException("Only owner can perform this action");
        }
    }
}
