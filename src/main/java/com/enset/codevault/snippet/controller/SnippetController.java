package com.enset.codevault.snippet.controller;

import com.enset.codevault.common.enums.Visibility;
import com.enset.codevault.snippet.dto.CreateSnippetRequest;
import com.enset.codevault.snippet.dto.ShareResponse;
import com.enset.codevault.snippet.dto.SnippetResponse;
import com.enset.codevault.snippet.dto.UpdateSnippetRequest;
import com.enset.codevault.snippet.service.SnippetService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

/**
 * @author ELHAID Yousef
 **/
@RestController
@RequestMapping("/api/snippets")
@RequiredArgsConstructor
public class SnippetController {

    private final SnippetService snippetService;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public SnippetResponse create(
            @Valid @RequestBody CreateSnippetRequest request,
            @AuthenticationPrincipal UserDetails userDetails) {
        return snippetService.create(request, userDetails.getUsername());
    }

    @GetMapping
    public Page<SnippetResponse> getMySnippets(
            @RequestParam(required = false) String language,
            @RequestParam(required = false) Visibility visibility,
            @PageableDefault(size = 10, sort = "createdAt",
                    direction = Sort.Direction.DESC) Pageable pageable,
            @AuthenticationPrincipal UserDetails userDetails) {
        return snippetService.getMySnippets(
                userDetails.getUsername(), language, visibility, pageable);
    }

    @GetMapping("/{id}")
    public SnippetResponse getById(
            @PathVariable Long id,
            @AuthenticationPrincipal UserDetails userDetails) {
        return snippetService.getById(id, userDetails.getUsername());
    }

    @PutMapping("/{id}")
    @PreAuthorize("@snippetService.isOwner(#id, authentication.principal.username)")
    public SnippetResponse update(
            @PathVariable Long id,
            @Valid @RequestBody UpdateSnippetRequest request,
            @AuthenticationPrincipal UserDetails userDetails) {
        return snippetService.update(id, request, userDetails.getUsername());
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @PreAuthorize("@snippetService.isOwner(#id, authentication.principal.username)")
    public void delete(
            @PathVariable Long id,
            @AuthenticationPrincipal UserDetails userDetails) {
        snippetService.delete(id, userDetails.getUsername());
    }

    @PostMapping("/{id}/share")
    @PreAuthorize("@snippetService.isOwner(#id, authentication.principal.username)")
    public ShareResponse generateShareToken(
            @PathVariable Long id,
            @AuthenticationPrincipal UserDetails userDetails) {
        return snippetService.generateShareToken(id, userDetails.getUsername());
    }

    @DeleteMapping("/{id}/share")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @PreAuthorize("@snippetService.isOwner(#id, authentication.principal.username)")
    public void revokeShareToken(
            @PathVariable Long id,
            @AuthenticationPrincipal UserDetails userDetails) {
        snippetService.revokeShareToken(id, userDetails.getUsername());
    }
}