package betacom.items.model;

import betacom.items.config.UserRevisionListener;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import org.hibernate.envers.RevisionEntity;
import org.hibernate.envers.RevisionNumber;
import org.hibernate.envers.RevisionTimestamp;

@Entity
@RevisionEntity(UserRevisionListener.class)
public class CustomRevisionEntity {
    @Id
    @RevisionNumber
    private int id;

    @RevisionTimestamp
    private long revisionDate;

    private String changedBy;

    public int getId() { return id; }
    public long getRevisionDate() { return revisionDate; }
    public String getChangedBy() { return changedBy; }
    public void setChangedBy(String changedBy) { this.changedBy = changedBy; }
}
