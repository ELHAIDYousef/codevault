package com.enset.codevault.star.controller;

import com.enset.codevault.snippet.dto.SnippetResponse;
import com.enset.codevault.star.service.StarService;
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
public class StarController {

    private final StarService starService;

    @PostMapping("/api/snippets/{snippetId}/star")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void star(
            @PathVariable Long snippetId,
            @AuthenticationPrincipal UserDetails userDetails) {
        starService.star(snippetId, userDetails.getUsername());
    }

    @DeleteMapping("/api/snippets/{snippetId}/star")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void unstar(
            @PathVariable Long snippetId,
            @AuthenticationPrincipal UserDetails userDetails) {
        starService.unstar(snippetId, userDetails.getUsername());
    }

    @GetMapping("/api/snippets/{snippetId}/star")
    public boolean isStarred(
            @PathVariable Long snippetId,
            @AuthenticationPrincipal UserDetails userDetails) {
        return starService.isStarred(snippetId, userDetails.getUsername());
    }

    @GetMapping("/api/me/starred")
    public Page<SnippetResponse> getStarredSnippets(
            @PageableDefault(size = 10, sort = "createdAt",
                    direction = Sort.Direction.DESC) Pageable pageable,
            @AuthenticationPrincipal UserDetails userDetails) {
        return starService.getStarredSnippets(userDetails.getUsername(), pageable);
    }
}