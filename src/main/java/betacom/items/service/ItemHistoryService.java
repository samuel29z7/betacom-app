package betacom.items.service;

import betacom.items.model.Item;
import betacom.items.repository.ItemRepository;
import betacom.items.security.SecurityUtils;
import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityNotFoundException;
import jakarta.persistence.PersistenceContext;
import lombok.RequiredArgsConstructor;
import org.hibernate.envers.AuditReader;
import org.hibernate.envers.AuditReaderFactory;
import org.hibernate.envers.query.AuditEntity;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class ItemHistoryService {

    @PersistenceContext
    private final EntityManager entityManager;
    private final ItemRepository itemRepository;
    private final ItemAuthorizationService itemAuthorizationService;

    public List<Object[]> getItemHistory(UUID itemId) {
        Item item = itemRepository.findByIdAndDeletedFalse(itemId)
            .orElseThrow(() -> new EntityNotFoundException("Item not found"));

        UUID currentUserId = SecurityUtils.getCurrentUserId();
        itemAuthorizationService.checkCanView(item, currentUserId);

        AuditReader reader = AuditReaderFactory.get(entityManager);

        return reader.createQuery()
            .forRevisionsOfEntity(Item.class, false, true)
            .add(AuditEntity.id().eq(itemId))
            .getResultList();
    }
}
