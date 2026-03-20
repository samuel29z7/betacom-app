package betacom.items.service;

import betacom.items.dto.ItemResponseDto;
import betacom.items.model.Item;
import betacom.items.repository.ItemRepository;
import jakarta.persistence.EntityNotFoundException;
import jakarta.persistence.OptimisticLockException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class ItemService {

    private final ItemRepository itemRepository;

    @Transactional
    public ItemResponseDto updateItem(UUID itemId, String title, String content, Integer version) {
        Item item = itemRepository.findById(itemId)
            .orElseThrow(() -> new EntityNotFoundException("Item not found"));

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

        Item savedItem = itemRepository.save(item);

        return ItemResponseDto.builder()
            .id(savedItem.getId())
            .title(savedItem.getTitle())
            .content(savedItem.getContent())
            .version(savedItem.getVersion())
            .deleted(savedItem.getDeleted())
            .createdAt(savedItem.getCreatedAt())
            .updatedAt(savedItem.getUpdatedAt())
            .build();
    }

    @Transactional
    public void softDeletedItem(UUID id) {
        Item item = itemRepository.findByIdAndDeletedFalse(id)
            .orElseThrow(() -> new EntityNotFoundException("Item not found"));

        item.setDeleted(true);
        item.setUpdatedAt(Instant.now());
        itemRepository.save(item);
    }
}
