package betacom.items;

import betacom.items.dto.ItemResponseDto;
import betacom.items.model.Item;
import betacom.items.model.User;
import betacom.items.repository.ItemRepository;
import betacom.items.service.ItemAuthorizationService;
import betacom.items.service.ItemService;
import jakarta.persistence.OptimisticLockException;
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
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ItemServiceTest {

    @Mock
    private ItemRepository itemRepository;

    @Mock
    private ItemAuthorizationService itemAuthorizationService;

    @InjectMocks
    private ItemService itemService;

    private final UUID itemId = UUID.randomUUID();
    private final UUID ownerId = UUID.randomUUID();
    private final UUID viewerId = UUID.randomUUID();

    private void mockCurrentUser(UUID userId) {
        Authentication authentication = mock(Authentication.class);
        when(authentication.getName()).thenReturn(userId.toString());

        SecurityContext securityContext = mock(SecurityContext.class);
        when(securityContext.getAuthentication()).thenReturn(authentication);

        SecurityContextHolder.setContext(securityContext);
    }

    @Test
    @DisplayName("Owner can successfully edit their item")
    void shouldAllowOwnerToEditItem() {
        Item item = Item.builder()
            .id(itemId)
            .version(1)
            .owner(User.builder().id(ownerId).build())
            .deleted(false)
            .title("Old title")
            .build();

        when(itemRepository.findById(itemId)).thenReturn(Optional.of(item));

        mockCurrentUser(ownerId);

        ItemResponseDto response = itemService.updateItem(itemId, "new title", null, 1);

        assertEquals("new title", response.title());
        verify(itemAuthorizationService).checkCanEdit(item, ownerId);
    }

    @Test
    @DisplayName("Viewer cannot edit the item and should get AccessDeniedException")
    void shouldThrowAccessDeniedForViewer() {
        Item item = Item.builder()
            .id(itemId)
            .version(1)
            .deleted(false)
            .owner(User.builder().id(ownerId).build())
            .build();

        when(itemRepository.findById(itemId)).thenReturn(Optional.of(item));

        mockCurrentUser(viewerId);

        // poprawnie dla void
        doThrow(new AccessDeniedException("Not owner"))
            .when(itemAuthorizationService)
            .checkCanEdit(item, viewerId);

        assertThrows(AccessDeniedException.class,
            () -> itemService.updateItem(itemId, "new title", null, 1));
    }

    @Test
    @DisplayName("Editing an item with wrong version should throw OptimisticLockException")
    void shouldThrowOptimisticLockExceptionForVersionConflict() {
        Item item = Item.builder()
            .id(itemId)
            .version(2)
            .deleted(false)
            .owner(User.builder().id(ownerId).build())
            .build();

        when(itemRepository.findById(itemId)).thenReturn(Optional.of(item));

        mockCurrentUser(ownerId);

        OptimisticLockException ex = assertThrows(OptimisticLockException.class,
            () -> itemService.updateItem(itemId, "new title", null, 1));
        assertTrue(ex.getMessage().contains("Version conflict"));
    }

    @Test
    @DisplayName("Editor can successfully edit the item")
    void shouldAllowEditorToEditItem() {
        UUID editorId = UUID.randomUUID();

        Item item = Item.builder()
            .id(itemId)
            .version(1)
            .deleted(false)
            .owner(User.builder().id(ownerId).build())
            .build();

        when(itemRepository.findById(itemId)).thenReturn(Optional.of(item));

        mockCurrentUser(editorId);

        doNothing().when(itemAuthorizationService).checkCanEdit(item, editorId);

        ItemResponseDto response = itemService.updateItem(itemId, "new title", null, 1);

        assertEquals("new title", response.title());
    }

    @Test
    @DisplayName("Stranger cannot edit the item and should get AccessDeniedException")
    void shouldThrowAccessDeniedForStranger() {
        UUID strangerId = UUID.randomUUID();

        Item item = Item.builder()
            .id(itemId)
            .version(1)
            .deleted(false)
            .owner(User.builder().id(ownerId).build())
            .build();

        when(itemRepository.findById(itemId)).thenReturn(Optional.of(item));

        mockCurrentUser(strangerId);

        doThrow(new AccessDeniedException("Forbidden"))
            .when(itemAuthorizationService)
            .checkCanEdit(item, strangerId);

        assertThrows(AccessDeniedException.class,
            () -> itemService.updateItem(itemId, "x", null, 1));
    }
}