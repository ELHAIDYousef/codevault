package com.enset.codevault.admin.controller;

import com.enset.codevault.admin.service.AdminService;
import com.enset.codevault.audit.entity.AuditLog;
import com.enset.codevault.user.dto.UserResponse;
import com.enset.codevault.user.dto.UserSummaryPageResponse;
import com.enset.codevault.user.enums.Role;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;

/**
 * @author ELHAID Yousef
 **/
@RestController
@RequestMapping("/api/admin")
@RequiredArgsConstructor
@PreAuthorize("hasRole('ADMIN')")
public class AdminController {

    private final AdminService adminService;

    @GetMapping("/users")
    public Page<UserSummaryPageResponse> getUsers(
            @RequestParam(required = false) String email,
            @RequestParam(required = false) Role role,
            @RequestParam(required = false) Boolean active,
            @PageableDefault(size = 20, sort = "createdAt",
                    direction = Sort.Direction.DESC) Pageable pageable) {
        return adminService.getUsers(email, role, active, pageable);
    }

    @GetMapping("/users/{id}")
    public UserResponse getUserById(@PathVariable Long id) {
        return adminService.getUserById(id);
    }

    @PatchMapping("/users/{id}/deactivate")
    public UserResponse deactivateUser(@PathVariable Long id) {
        return adminService.deactivateUser(id);
    }

    @PatchMapping("/users/{id}/reactivate")
    public UserResponse reactivateUser(@PathVariable Long id) {
        return adminService.reactivateUser(id);
    }

    @DeleteMapping("/snippets/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteSnippet(@PathVariable Long id) {
        adminService.deleteSnippet(id);
    }

    @GetMapping("/audit-logs")
    public Page<AuditLog> getAuditLogs(
            @RequestParam(required = false) String performedBy,
            @RequestParam(required = false) String action,
            @RequestParam(required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime from,
            @RequestParam(required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime to,
            @PageableDefault(size = 20, sort = "timestamp",
                    direction = Sort.Direction.DESC) Pageable pageable) {
        return adminService.getAuditLogs(performedBy, action, from, to, pageable);
    }
}