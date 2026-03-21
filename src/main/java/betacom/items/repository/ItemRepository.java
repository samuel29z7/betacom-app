package betacom.items.repository;

import betacom.items.model.Item;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface ItemRepository extends JpaRepository<Item, UUID> {
    Optional<Item> findByIdAndDeletedFalse(UUID id);

    @Query("""
        SELECT DISTINCT i FROM Item i
        LEFT JOIN ItemPermission p ON p.item = i
        WHERE i.deleted = false AND (
            i.owner.id = :userId OR
            p.user.id = :userId
        )
    """)
    List<Item> findAllAccessibleByUser(@Param("userId") UUID userId);
}
