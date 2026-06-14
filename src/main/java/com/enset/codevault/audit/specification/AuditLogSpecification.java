package com.enset.codevault.audit.specification;

import com.enset.codevault.audit.entity.AuditLog;
import org.springframework.data.jpa.domain.Specification;

import java.time.LocalDateTime;

/**
 * @author ELHAID Yousef
 **/
public class AuditLogSpecification {

    private AuditLogSpecification() {}

    public static Specification<AuditLog> performedBy(String performedBy) {
        return (root, query, cb) ->
                performedBy == null ? null
                        : cb.equal(root.get("performedBy"), performedBy);
    }

    public static Specification<AuditLog> hasAction(String action) {
        return (root, query, cb) ->
                action == null ? null
                        : cb.equal(root.get("action"), action);
    }

    public static Specification<AuditLog> after(LocalDateTime from) {
        return (root, query, cb) ->
                from == null ? null
                        : cb.greaterThanOrEqualTo(root.get("timestamp"), from);
    }

    public static Specification<AuditLog> before(LocalDateTime to) {
        return (root, query, cb) ->
                to == null ? null
                        : cb.lessThanOrEqualTo(root.get("timestamp"), to);
    }
}