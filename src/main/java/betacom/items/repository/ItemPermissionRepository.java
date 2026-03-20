package betacom.items.repository;

import betacom.items.model.ItemPermission;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
public interface ItemPermissionRepository extends JpaRepository<ItemPermission, UUID> {
    Optional<ItemPermission> findByItemIdAndUserId(UUID itemId, UUID userId);
}
