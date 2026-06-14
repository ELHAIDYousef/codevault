package com.enset.codevault.snippet.controller;

import com.enset.codevault.collection.dto.CollectionResponse;
import com.enset.codevault.collection.service.CollectionService;
import com.enset.codevault.snippet.dto.SnippetResponse;
import com.enset.codevault.snippet.service.SnippetService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

/**
 * @author ELHAID Yousef
 **/
@RestController
@RequestMapping("/public")
@RequiredArgsConstructor
public class PublicSnippetController {

    private final SnippetService snippetService;
    private final CollectionService collectionService;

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
}