package betacom.items.service;

import betacom.items.model.Item;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import org.hibernate.envers.AuditReader;
import org.hibernate.envers.AuditReaderFactory;
import org.hibernate.envers.query.AuditEntity;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;

@Service
public class ItemHistoryService {

    @PersistenceContext
    private EntityManager entityManager;

    public List<Object[]> getItemHistory(UUID itemId) {
        AuditReader reader = AuditReaderFactory.get(entityManager);
        return reader.createQuery()
            .forRevisionsOfEntity(Item.class, false, true)
            .add(AuditEntity.id().eq(itemId))
            .getResultList();
    }
}
