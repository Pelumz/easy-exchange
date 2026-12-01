package exchange.easy.api.service;

import exchange.easy.api.domain.AuditEvent;
import exchange.easy.api.domain.AuditEventRepository;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AuditService {
    private final AuditEventRepository repo;

    public AuditService(AuditEventRepository repo) {
        this.repo = repo;
    }

    @Transactional
    public void record(String action, String entityType, String entityId, String detail) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        String actor = auth != null && auth.isAuthenticated() ? String.valueOf(auth.getPrincipal()) : "system";
        recordAs(actor, action, entityType, entityId, detail);
    }

    @Transactional
    public void recordAs(String actor, String action, String entityType, String entityId, String detail) {
        AuditEvent e = new AuditEvent();
        e.setActor(actor);
        e.setAction(action);
        e.setEntityType(entityType);
        e.setEntityId(entityId);
        e.setDetail(detail);
        repo.save(e);
    }
}
