package betacom.items.controller;

import betacom.items.dto.ShareItemRequestDto;
import betacom.items.dto.ShareItemResponseDto;
import betacom.items.dto.ShareResultDto;
import betacom.items.model.ItemPermission;
import betacom.items.service.ItemPermissionService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

@RestController
@RequestMapping("/items")
@RequiredArgsConstructor
public class ItemPermissionController {

    private final ItemPermissionService itemPermissionService;

    @PostMapping("/{id}/share")
    public ResponseEntity<ShareItemResponseDto> shareItem(@PathVariable UUID id, @RequestBody ShareItemRequestDto request) {
        ShareResultDto result = itemPermissionService.shareItem(id, request.userId(), ItemPermission.Role.valueOf(request.role()));

        HttpStatus status = result.created() ? HttpStatus.CREATED : HttpStatus.OK;

        return ResponseEntity.status(status).body(result.shareItemResponseDto());
    }

    @DeleteMapping("/{id}/share/{userId}")
    public ResponseEntity<Void> revokeAccess(@PathVariable UUID id, @PathVariable UUID userId) {
        itemPermissionService.revokeAccess(id, userId);
        return ResponseEntity.noContent().build(); // 204 No Content
    }
}
