package betacom.items.controller;

import betacom.items.dto.CreateItemRequestDto;
import betacom.items.dto.ItemListResponseDto;
import betacom.items.dto.ItemResponseDto;
import betacom.items.dto.UpdateItemRequestDto;
import betacom.items.service.ItemService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/items")
@RequiredArgsConstructor
public class ItemController {
    private final ItemService itemService;

    @GetMapping("/{id}")
    public ResponseEntity<ItemResponseDto> getItem(@PathVariable UUID id) {
        return ResponseEntity.ok(itemService.getItem(id));
    }

    @GetMapping
    public ResponseEntity<List<ItemListResponseDto>> getItems() {
        return ResponseEntity.ok(itemService.getItems());
    }

    @PatchMapping("/{id}")
    public ResponseEntity<ItemResponseDto> updateItem(@PathVariable UUID id, @RequestBody UpdateItemRequestDto request) {
        ItemResponseDto itemResponseDto = itemService.updateItem(
            id,
            request.title(),
            request.content(),
            request.version()
        );

        return ResponseEntity.ok(itemResponseDto);
    }

    @PostMapping
    public ResponseEntity<ItemResponseDto> createItem(@RequestBody @Valid CreateItemRequestDto request) {
        ItemResponseDto response = itemService.createItem(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteItem(@PathVariable UUID id) {
        itemService.softDeletedItem(id);

        return ResponseEntity.noContent().build();
    }
}
