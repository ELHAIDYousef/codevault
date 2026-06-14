package com.enset.codevault.admin.service;

import com.enset.codevault.audit.entity.AuditLog;
import com.enset.codevault.audit.service.AuditLogService;
import com.enset.codevault.comment.repository.CommentRepository;
import com.enset.codevault.exception.SnippetNotFoundException;
import com.enset.codevault.exception.UserAlreadyDeactivatedException;
import com.enset.codevault.exception.UserNotFoundException;
import com.enset.codevault.snippet.entity.Snippet;
import com.enset.codevault.snippet.repository.SnippetRepository;
import com.enset.codevault.user.dto.UserResponse;
import com.enset.codevault.user.dto.UserSummaryPageResponse;
import com.enset.codevault.user.entity.User;
import com.enset.codevault.user.enums.Role;
import com.enset.codevault.user.repository.UserRepository;
import com.enset.codevault.star.repository.StarRepository;
import com.enset.codevault.save.repository.SaveRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * @author ELHAID Yousef
 **/
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class AdminService {

    private final UserRepository userRepository;
    private final SnippetRepository snippetRepository;
    private final AuditLogService auditLogService;
    private final CommentRepository commentRepository;
    private final StarRepository starRepository;
    private final SaveRepository saveRepository;

    public Page<UserSummaryPageResponse> getUsers(
            String email,
            Role role,
            Boolean active,
            Pageable pageable
    ) {
        return userRepository.findWithFilters(email, role, active, pageable)
                .map(this::toSummaryResponse);
    }

    public UserResponse getUserById(Long id) {
        return userRepository.findById(id)
                .map(this::toUserResponse)
                .orElseThrow(() -> new UserNotFoundException(id));
    }

    @Transactional
    public UserResponse deactivateUser(Long id) {
        User user = userRepository.findByIdAndActiveTrue(id)
                .orElseThrow(() -> {
                    if (!userRepository.existsById(id)) {
                        return new UserNotFoundException(id);
                    }
                    return new UserAlreadyDeactivatedException(id);
                });

        user.setActive(false);

        String adminEmail = SecurityContextHolder.getContext()
                .getAuthentication().getName();

        auditLogService.log(
                "DEACTIVATE_USER",
                "USER",
                String.valueOf(id),
                adminEmail,
                "Deactivated user: " + user.getEmail()
        );

        return toUserResponse(user);
    }

    @Transactional
    public UserResponse reactivateUser(Long id) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new UserNotFoundException(id));

        if (user.isActive()) {
            throw new UserAlreadyDeactivatedException(id);
        }

        user.setActive(true);

        String adminEmail = SecurityContextHolder.getContext()
                .getAuthentication().getName();

        auditLogService.log(
                "REACTIVATE_USER",
                "USER",
                String.valueOf(id),
                adminEmail,
                "Reactivated user: " + user.getEmail()
        );

        return toUserResponse(user);
    }

    @Transactional
    public void deleteSnippet(Long snippetId) {
        Snippet snippet = snippetRepository.findById(snippetId)
                .orElseThrow(() -> new SnippetNotFoundException(snippetId));

        String adminEmail = SecurityContextHolder.getContext()
                .getAuthentication().getName();

        auditLogService.log(
                "DELETE_SNIPPET",
                "SNIPPET",
                String.valueOf(snippetId),
                adminEmail,
                "Admin deleted snippet: " + snippet.getTitle()
                        + " owned by: " + snippet.getOwner().getEmail()
        );

        starRepository.deleteAllBySnippetId(snippetId);
        saveRepository.deleteAllBySnippetId(snippetId);
        commentRepository.deleteAllBySnippetId(snippetId);
        snippetRepository.delete(snippet);
    }

    public Page<AuditLog> getAuditLogs(
            String performedBy,
            String action,
            java.time.LocalDateTime from,
            java.time.LocalDateTime to,
            Pageable pageable
    ) {
        return auditLogService.getLogs(performedBy, action, from, to, pageable);
    }

    private UserSummaryPageResponse toSummaryResponse(User user) {
        return UserSummaryPageResponse.builder()
                .id(user.getId())
                .email(user.getEmail())
                .username(user.getUsername())
                .provider(user.getProvider())
                .role(user.getRole())
                .active(user.isActive())
                .createdAt(user.getCreatedAt())
                .build();
    }

    private UserResponse toUserResponse(User user) {
        return UserResponse.builder()
                .id(user.getId())
                .email(user.getEmail())
                .username(user.getUsername())
                .displayName(user.getDisplayName())
                .avatarUrl(user.getAvatarUrl())
                .provider(user.getProvider())
                .role(user.getRole())
                .active(user.isActive())
                .createdAt(user.getCreatedAt())
                .build();
    }
}