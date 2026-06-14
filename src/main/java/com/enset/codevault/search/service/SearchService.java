package com.enset.codevault.search.service;

import com.enset.codevault.snippet.dto.SnippetResponse;
import com.enset.codevault.snippet.entity.Snippet;
import com.enset.codevault.snippet.mapper.SnippetMapper;
import com.enset.codevault.snippet.repository.SnippetRepository;
import com.enset.codevault.snippet.specification.SnippetSpecification;
import com.enset.codevault.user.entity.User;
import com.enset.codevault.user.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * @author ELHAID Yousef
 **/
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class SearchService {

    private final SnippetRepository snippetRepository;
    private final UserRepository userRepository;
    private final SnippetMapper snippetMapper;

    public Page<SnippetResponse> search(
            String keyword,
            String language,
            List<String> tags,
            String currentUserEmail,
            Pageable pageable
    ) {
        User currentUser = userRepository.findByEmail(currentUserEmail).orElseThrow();

        Specification<Snippet> spec = Specification.allOf(
                SnippetSpecification.visibleToUser(currentUser),
                SnippetSpecification.containsKeyword(keyword),
                SnippetSpecification.hasLanguage(language),
                SnippetSpecification.hasAllTags(tags)
        );

        return snippetRepository.findAll(spec, pageable)
                .map(snippetMapper::toResponse);
    }

    public Page<SnippetResponse> getPublicFeed(
            String language,
            List<String> tags,
            Pageable pageable
    ) {
        Specification<Snippet> spec = Specification.allOf(
                SnippetSpecification.isPublic(),
                SnippetSpecification.hasLanguage(language),
                SnippetSpecification.hasAllTags(tags)
        );
        return snippetRepository.findAll(spec, pageable)
                .map(snippetMapper::toResponse);
    }
}