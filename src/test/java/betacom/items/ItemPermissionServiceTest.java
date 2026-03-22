package betacom.items;

import betacom.items.dto.ShareResultDto;
import betacom.items.model.Item;
import betacom.items.model.ItemPermission;
import betacom.items.model.User;
import betacom.items.repository.ItemPermissionRepository;
import betacom.items.repository.ItemRepository;
import betacom.items.service.ItemPermissionService;
import jakarta.persistence.EntityNotFoundException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;

import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;


@ExtendWith(MockitoExtension.class)
public class ItemPermissionServiceTest {
    @Mock
    private ItemRepository itemRepository;
    @Mock
    private ItemPermissionRepository itemPermissionRepository;
    @InjectMocks
    private ItemPermissionService itemPermissionService;

    private UUID itemId;
    private UUID ownerId;
    private UUID targetUserId;

    @BeforeEach
    void setUp() {
        itemId = UUID.randomUUID();
        ownerId = UUID.randomUUID();
        targetUserId = UUID.randomUUID();
    }

    private void mockCurrentUser(UUID userId) {
        Authentication authentication = mock(Authentication.class);
        when(authentication.getName()).thenReturn(userId.toString());

        SecurityContext context = mock(SecurityContext.class);
        when(context.getAuthentication()).thenReturn(authentication);

        SecurityContextHolder.setContext(context);
    }

    private Item createItem(UUID ownerId) {
        return Item.builder()
            .id(itemId)
            .owner(User.builder().id(ownerId).build())
            .build();
    }

    @Test
    @DisplayName("Should create new permission when owner shares item")
    void shouldCreatePermissionWhenOwnerSharesItem() {
        Item item = createItem(ownerId);

        when(itemRepository.findById(itemId)).thenReturn(Optional.of(item));
        when(itemPermissionRepository.findByItemIdAndUserId(itemId, targetUserId))
            .thenReturn(Optional.empty());

        mockCurrentUser(ownerId);

        ShareResultDto result = itemPermissionService.shareItem(
            itemId, targetUserId, ItemPermission.Role.VIEWER);

        assertTrue(result.created());
        verify(itemPermissionRepository).save(any(ItemPermission.class));
    }

    @Test
    @DisplayName("Should throw AccessDeniedException when non-owner tries to share item")
    void shouldThrowAccessDeniedWhenNonOwnerSharesItem() {
        UUID strangerId = UUID.randomUUID();

        Item item = createItem(ownerId);

        when(itemRepository.findById(itemId)).thenReturn(Optional.of(item));
        mockCurrentUser(strangerId);

        assertThrows(AccessDeniedException.class,
            () -> itemPermissionService.shareItem(
                itemId, targetUserId, ItemPermission.Role.VIEWER));
    }

    @Test
    @DisplayName("Should throw IllegalArgumentException when trying to share item with self")
    void shouldThrowWhenSharingItemWithSelf() {
        Item item = createItem(ownerId);

        when(itemRepository.findById(itemId)).thenReturn(Optional.of(item));
        mockCurrentUser(ownerId);

        assertThrows(IllegalArgumentException.class,
            () -> itemPermissionService.shareItem(
                itemId, ownerId, ItemPermission.Role.VIEWER));
    }

    @Test
    @DisplayName("Should update role when sharing item that already has permission")
    void shouldUpdateRoleWhenPermissionExists() {
        Item item = createItem(ownerId);

        ItemPermission existing = ItemPermission.builder()
            .item(item)
            .id(targetUserId)
            .role(ItemPermission.Role.VIEWER)
            .build();

        when(itemRepository.findById(itemId)).thenReturn(Optional.of(item));
        when(itemPermissionRepository.findByItemIdAndUserId(itemId, targetUserId))
            .thenReturn(Optional.of(existing));

        mockCurrentUser(ownerId);

        ShareResultDto result = itemPermissionService.shareItem(
            itemId, targetUserId, ItemPermission.Role.EDITOR);

        assertFalse(result.created());
        assertEquals(ItemPermission.Role.EDITOR, existing.getRole());
        verify(itemPermissionRepository).save(existing);
    }

    @Test
    @DisplayName("Should throw EntityNotFoundException when item does not exist")
    void shouldThrowWhenItemNotFound() {
        when(itemRepository.findById(itemId)).thenReturn(Optional.empty());

        assertThrows(EntityNotFoundException.class,
            () -> itemPermissionService.shareItem(
                itemId, targetUserId, ItemPermission.Role.VIEWER));
    }
}
