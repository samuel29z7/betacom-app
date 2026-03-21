package betacom.items.service;

import betacom.items.dto.CreateItemRequestDto;
import betacom.items.dto.ItemListResponseDto;
import betacom.items.dto.ItemResponseDto;
import betacom.items.model.Item;
import betacom.items.model.User;
import betacom.items.repository.ItemPermissionRepository;
import betacom.items.repository.ItemRepository;
import betacom.items.security.SecurityUtils;
import jakarta.persistence.EntityNotFoundException;
import jakarta.persistence.OptimisticLockException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class ItemService {
    private final ItemRepository itemRepository;
    private final ItemAuthorizationService itemAuthorizationService;
    private final ItemPermissionRepository itemPermissionRepository;

    @Transactional
    public ItemResponseDto updateItem(UUID itemId, String title, String content, Integer version) {
        Item item = itemRepository.findById(itemId)
            .orElseThrow(() -> new EntityNotFoundException("Item not found"));

        if (item.getDeleted()) {
            throw new EntityNotFoundException("Item not found");
        }

        UUID currentUserId = SecurityUtils.getCurrentUserId();
        itemAuthorizationService.checkCanEdit(item, currentUserId);

        if (!item.getVersion().equals(version)) {
            throw new OptimisticLockException("Version conflict: current version is " + item.getVersion());
        }

        if (title != null) {
            item.setTitle(title);
        }

        if (content != null) {
            item.setContent(content);
        }

        item.setUpdatedAt(Instant.now());

        itemRepository.save(item);

        return ItemResponseDto.builder()
            .id(item.getId())
            .title(item.getTitle())
            .content(item.getContent())
            .version(item.getVersion())
            .updatedAt(item.getUpdatedAt())
            .build();
    }

    @Transactional
    public void softDeletedItem(UUID id) {
        Item item = itemRepository.findByIdAndDeletedFalse(id)
            .orElseThrow(() -> new EntityNotFoundException("Item not found"));

        UUID currentUserId = SecurityUtils.getCurrentUserId();

        itemAuthorizationService.checkIsOwner(item, currentUserId);

        item.setDeleted(true);
        item.setUpdatedAt(Instant.now());
        itemRepository.save(item);
    }

    @Transactional
    public ItemResponseDto getItem(UUID itemId) {

        Item item = itemRepository.findById(itemId)
            .orElseThrow(() -> new EntityNotFoundException("Item not found"));

        UUID currentUserId = SecurityUtils.getCurrentUserId();

        itemAuthorizationService.checkCanView(item, currentUserId);

        return ItemResponseDto.builder()
            .id(item.getId())
            .title(item.getTitle())
            .content(item.getContent())
            .version(item.getVersion())
            .deleted(item.getDeleted())
            .createdAt(item.getCreatedAt())
            .updatedAt(item.getUpdatedAt())
            .build();
    }

    @Transactional
    public ItemResponseDto createItem(CreateItemRequestDto request) {
        UUID currentUserId = SecurityUtils.getCurrentUserId();

        Item item = Item.builder()
            .title(request.title())
            .content(request.content())
            .owner(User.builder().id(currentUserId).build())
            .deleted(false)
            .createdAt(Instant.now())
            .updatedAt(Instant.now())
            .version(0)
            .build();

        Item savedItem = itemRepository.save(item);

        return ItemResponseDto.builder()
            .id(savedItem.getId())
            .title(savedItem.getTitle())
            .content(savedItem.getContent())
            .version(savedItem.getVersion())
            .createdAt(savedItem.getCreatedAt())
            .updatedAt(savedItem.getUpdatedAt())
            .build();
    }

    @Transactional(readOnly = true)
    public List<ItemListResponseDto> getItems() {
        UUID currentUserId = SecurityUtils.getCurrentUserId();

        List<Item> items = itemRepository.findAllAccessibleByUser(currentUserId);

        return items.stream()
            .map(item -> mapToListResponseDto(item, currentUserId))
            .toList();
    }

    private ItemListResponseDto mapToListResponseDto(Item item, UUID currentUserId) {
        String myRole;

        if (item.getOwner().getId().equals(currentUserId)) {
            myRole = "OWNER";
        } else {
            myRole = itemPermissionRepository
                .findByItemIdAndUserId(item.getId(), currentUserId)
                .map(p -> p.getRole().name())
                .orElse("VIEWER");
        }

        return ItemListResponseDto.builder()
            .id(item.getId())
            .title(item.getTitle())
            .content(item.getContent())
            .version(item.getVersion())
            .ownerId(item.getOwner().getId())
            .myRole(myRole)
            .updatedAt(item.getUpdatedAt())
            .build();
    }
}
