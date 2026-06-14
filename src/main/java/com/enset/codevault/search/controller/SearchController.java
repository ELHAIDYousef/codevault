package com.enset.codevault.search.controller;

import com.enset.codevault.search.service.SearchService;
import com.enset.codevault.snippet.dto.SnippetResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * @author ELHAID Yousef
 **/
@RestController
@RequestMapping("/api/search")
@RequiredArgsConstructor
public class SearchController {

    private final SearchService searchService;

    @GetMapping
    public Page<SnippetResponse> search(
            @RequestParam(required = false) String q,
            @RequestParam(required = false) String lang,
            @RequestParam(required = false) List<String> tags,
            @PageableDefault(size = 10, sort = "createdAt",
                    direction = Sort.Direction.DESC) Pageable pageable,
            @AuthenticationPrincipal UserDetails userDetails) {
        return searchService.search(
                q,
                lang,
                tags,
                userDetails.getUsername(),
                pageable
        );
    }
}