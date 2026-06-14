package com.enset.codevault.snippet.controller;

import com.enset.codevault.collection.dto.CollectionResponse;
import com.enset.codevault.collection.service.CollectionService;
import com.enset.codevault.snippet.dto.SnippetResponse;
import com.enset.codevault.snippet.service.SnippetService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.web.bind.annotation.*;
import com.enset.codevault.search.service.SearchService;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import java.util.List;

/**
 * @author ELHAID Yousef
 **/
@RestController
@RequestMapping("/public")
@RequiredArgsConstructor
public class PublicSnippetController {

    private final SnippetService snippetService;
    private final CollectionService collectionService;
    private final SearchService searchService;

    @GetMapping("/snippets/{shareToken}")
    public SnippetResponse getByShareToken(@PathVariable String shareToken) {
        return snippetService.getByShareToken(shareToken);
    }

    @GetMapping("/snippets/view/{id}")
    public SnippetResponse getPublicSnippetById(@PathVariable Long id) {
        return snippetService.getPublicSnippetById(id);
    }

    @GetMapping("/collections/{shareToken}")
    public CollectionResponse getCollectionByShareToken(@PathVariable String shareToken) {
        return collectionService.getByShareToken(shareToken);
    }

    @GetMapping("/feed")
    public Page<SnippetResponse> getFeed(
            @RequestParam(required = false) String lang,
            @RequestParam(required = false) List<String> tags,
            @RequestParam(defaultValue = "recent") String sort,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {

        Sort sortOrder = "stars".equals(sort)
                ? Sort.by(Sort.Direction.DESC, "starCount")
                : Sort.by(Sort.Direction.DESC, "createdAt");

        Pageable pageable = PageRequest.of(page, size, sortOrder);
        return searchService.getPublicFeed(lang, tags, pageable);
    }
}