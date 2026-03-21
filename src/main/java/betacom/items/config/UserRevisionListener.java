package betacom.items.config;

import betacom.items.model.CustomRevisionEntity;
import betacom.items.security.SecurityUtils;
import org.hibernate.envers.RevisionListener;

public class UserRevisionListener implements RevisionListener {

    @Override
    public void newRevision(Object revisionEntity) {
        CustomRevisionEntity rev = (CustomRevisionEntity) revisionEntity;
        rev.setChangedBy(SecurityUtils.getCurrentLogin());
    }
}
