package com.enset.codevault.save.controller;

import com.enset.codevault.save.service.SaveService;
import com.enset.codevault.snippet.dto.SnippetResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

/**
 * @author ELHAID Yousef
 **/
@RestController
@RequiredArgsConstructor
public class SaveController {

    private final SaveService saveService;

    @PostMapping("/api/snippets/{snippetId}/save")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void save(
            @PathVariable Long snippetId,
            @AuthenticationPrincipal UserDetails userDetails) {
        saveService.save(snippetId, userDetails.getUsername());
    }

    @DeleteMapping("/api/snippets/{snippetId}/save")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void unsave(
            @PathVariable Long snippetId,
            @AuthenticationPrincipal UserDetails userDetails) {
        saveService.unsave(snippetId, userDetails.getUsername());
    }

    @GetMapping("/api/snippets/{snippetId}/save")
    public boolean isSaved(
            @PathVariable Long snippetId,
            @AuthenticationPrincipal UserDetails userDetails) {
        return saveService.isSaved(snippetId, userDetails.getUsername());
    }

    @GetMapping("/api/me/saved")
    public Page<SnippetResponse> getSavedSnippets(
            @PageableDefault(size = 10, sort = "createdAt",
                    direction = Sort.Direction.DESC) Pageable pageable,
            @AuthenticationPrincipal UserDetails userDetails) {
        return saveService.getSavedSnippets(userDetails.getUsername(), pageable);
    }
}