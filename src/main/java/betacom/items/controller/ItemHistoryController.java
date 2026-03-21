package betacom.items.controller;

import betacom.items.dto.ItemRevisionDto;
import betacom.items.model.CustomRevisionEntity;
import betacom.items.model.Item;
import betacom.items.service.ItemHistoryService;
import lombok.RequiredArgsConstructor;
import org.hibernate.envers.DefaultRevisionEntity;
import org.springframework.data.history.RevisionMetadata;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/items")
@RequiredArgsConstructor
public class ItemHistoryController {
    private final ItemHistoryService itemHistoryService;

    @GetMapping("/{id}/history")
    public ResponseEntity<List<ItemRevisionDto>> getItemHistory(@PathVariable UUID id) {
        List<Object[]> revisions = itemHistoryService.getItemHistory(id);

        List<ItemRevisionDto> itemRevisions = revisions.stream().map(r -> {
            Item item = (Item) r[0];
            CustomRevisionEntity revEntity = (CustomRevisionEntity) r[1];
            RevisionMetadata.RevisionType revType = (RevisionMetadata.RevisionType) r[2];

            return ItemRevisionDto.builder()
                .revision(revEntity.getId())
                .revisionType(revType.name())
                .timestamp(Instant.ofEpochMilli(revEntity.getRevisionDate()))
                .title(item.getTitle())
                .content(item.getContent())
                .build();
            }).toList();

        return ResponseEntity.ok(itemRevisions);
    }
}
