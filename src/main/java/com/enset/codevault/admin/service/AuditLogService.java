package com.enset.codevault.audit.service;

import com.enset.codevault.audit.entity.AuditLog;
import com.enset.codevault.audit.repository.AuditLogRepository;
import com.enset.codevault.audit.specification.AuditLogSpecification;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;


import java.time.LocalDateTime;

/**
 * @author ELHAID Yousef
 **/
@Slf4j
@Service
@RequiredArgsConstructor
public class AuditLogService {

    private final AuditLogRepository auditLogRepository;

    @Async
    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void log(String action, String resourceType, String resourceId,
                    String performedBy, String details) {
        try {
            AuditLog auditLog = AuditLog.builder()
                    .action(action)
                    .resourceType(resourceType)
                    .resourceId(resourceId)
                    .performedBy(performedBy)
                    .details(details)
                    .build();
            auditLogRepository.save(auditLog);
        } catch (Exception e) {
            log.error("Failed to persist audit log — action={} performedBy={}: {}",
                    action, performedBy, e.getMessage());
        }
    }

    @Transactional(readOnly = true)
    public Page<AuditLog> getLogs(
            String performedBy,
            String action,
            LocalDateTime from,
            LocalDateTime to,
            Pageable pageable
    ) {
        Specification<AuditLog> spec = Specification.allOf(
                AuditLogSpecification.performedBy(performedBy),
                AuditLogSpecification.hasAction(action),
                AuditLogSpecification.after(from),
                AuditLogSpecification.before(to)
        );
        return auditLogRepository.findAll(spec, pageable);
    }
}