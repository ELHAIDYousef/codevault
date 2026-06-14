package com.enset.codevault.collection.controller;

import com.enset.codevault.collection.dto.CollectionResponse;
import com.enset.codevault.collection.dto.CollectionShareResponse;
import com.enset.codevault.collection.dto.CreateCollectionRequest;
import com.enset.codevault.collection.dto.UpdateCollectionRequest;
import com.enset.codevault.collection.service.CollectionService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * @author ELHAID Yousef
 **/
@RestController
@RequestMapping("/api/collections")
@RequiredArgsConstructor
public class CollectionController {

    private final CollectionService collectionService;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public CollectionResponse create(
            @Valid @RequestBody CreateCollectionRequest request,
            @AuthenticationPrincipal UserDetails userDetails) {
        return collectionService.create(request, userDetails.getUsername());
    }

    @GetMapping
    public List<CollectionResponse> getMyCollections(
            @AuthenticationPrincipal UserDetails userDetails) {
        return collectionService.getMyCollections(userDetails.getUsername());
    }

    @GetMapping("/{id}")
    @PreAuthorize("@collectionService.isOwner(#id, authentication.principal.username)")
    public CollectionResponse getById(
            @PathVariable Long id,
            @AuthenticationPrincipal UserDetails userDetails) {
        return collectionService.getById(id, userDetails.getUsername());
    }

    @PutMapping("/{id}")
    @PreAuthorize("@collectionService.isOwner(#id, authentication.principal.username)")
    public CollectionResponse update(
            @PathVariable Long id,
            @Valid @RequestBody UpdateCollectionRequest request,
            @AuthenticationPrincipal UserDetails userDetails) {
        return collectionService.update(id, request, userDetails.getUsername());
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @PreAuthorize("@collectionService.isOwner(#id, authentication.principal.username)")
    public void delete(
            @PathVariable Long id,
            @AuthenticationPrincipal UserDetails userDetails) {
        collectionService.delete(id, userDetails.getUsername());
    }

    @PostMapping("/{id}/snippets/{snippetId}")
    @PreAuthorize("@collectionService.isOwner(#id, authentication.principal.username)")
    public CollectionResponse addSnippet(
            @PathVariable Long id,
            @PathVariable Long snippetId,
            @AuthenticationPrincipal UserDetails userDetails) {
        return collectionService.addSnippet(id, snippetId, userDetails.getUsername());
    }

    @DeleteMapping("/{id}/snippets/{snippetId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @PreAuthorize("@collectionService.isOwner(#id, authentication.principal.username)")
    public void removeSnippet(
            @PathVariable Long id,
            @PathVariable Long snippetId,
            @AuthenticationPrincipal UserDetails userDetails) {
        collectionService.removeSnippet(id, snippetId, userDetails.getUsername());
    }

    @PostMapping("/{id}/share")
    @PreAuthorize("@collectionService.isOwner(#id, authentication.principal.username)")
    public CollectionShareResponse generateShareToken(
            @PathVariable Long id,
            @AuthenticationPrincipal UserDetails userDetails) {
        return collectionService.generateShareToken(id, userDetails.getUsername());
    }

    @DeleteMapping("/{id}/share")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @PreAuthorize("@collectionService.isOwner(#id, authentication.principal.username)")
    public void revokeShareToken(
            @PathVariable Long id,
            @AuthenticationPrincipal UserDetails userDetails) {
        collectionService.revokeShareToken(id, userDetails.getUsername());
    }
}