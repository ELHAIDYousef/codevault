package com.enset.codevault.snippet.service;

import com.enset.codevault.comment.repository.CommentRepository;
import com.enset.codevault.common.enums.Visibility;
import com.enset.codevault.exception.InvalidShareTokenException;
import com.enset.codevault.exception.SnippetAlreadySharedException;
import com.enset.codevault.exception.SnippetNotFoundException;
import com.enset.codevault.snippet.dto.CreateSnippetRequest;
import com.enset.codevault.snippet.dto.ShareResponse;
import com.enset.codevault.snippet.dto.SnippetResponse;
import com.enset.codevault.snippet.dto.UpdateSnippetRequest;
import com.enset.codevault.snippet.entity.Snippet;
import com.enset.codevault.snippet.mapper.SnippetMapper;
import com.enset.codevault.snippet.repository.SnippetRepository;
import com.enset.codevault.snippet.specification.SnippetSpecification;
import com.enset.codevault.tag.service.TagService;
import com.enset.codevault.user.entity.User;
import com.enset.codevault.user.repository.UserRepository;
import com.enset.codevault.star.repository.StarRepository;
import com.enset.codevault.save.repository.SaveRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

/**
 * @author ELHAID Yousef
 **/
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class SnippetService {

    private final SnippetRepository snippetRepository;
    private final UserRepository userRepository;
    private final TagService tagService;
    private final SnippetMapper snippetMapper;
    private final CommentRepository commentRepository;
    private final StarRepository starRepository;
    private final SaveRepository saveRepository;

    @Transactional
    public SnippetResponse create(CreateSnippetRequest request, String email) {
        User owner = userRepository.findByEmail(email).orElseThrow();

        Snippet snippet = Snippet.builder()
                .title(request.getTitle())
                .description(request.getDescription())
                .code(request.getCode())
                .language(request.getLanguage().toLowerCase())
                .visibility(request.getVisibility() != null ? request.getVisibility() : Visibility.PRIVATE)
                .owner(owner)
                .tags(tagService.resolveTags(request.getTags()))
                .build();

        return snippetMapper.toResponse(snippetRepository.save(snippet));
    }

    public Page<SnippetResponse> getMySnippets(
            String email,
            String language,
            Visibility visibility,
            Pageable pageable
    ) {
        User owner = userRepository.findByEmail(email).orElseThrow();

        Specification<Snippet> spec = Specification.allOf(
                SnippetSpecification.ownedBy(owner),
                SnippetSpecification.hasLanguage(language),
                SnippetSpecification.hasVisibility(visibility)
        );

        return snippetRepository.findAll(spec, pageable)
                .map(snippetMapper::toResponse);
    }

    public SnippetResponse getById(Long id, String email) {
        Snippet snippet = snippetRepository.findByIdWithDetails(id)
                .orElseThrow(() -> new SnippetNotFoundException(id));

        boolean isOwner = snippet.getOwner().getEmail().equals(email);
        boolean isPublic = snippet.getVisibility() == Visibility.PUBLIC;

        if (!isOwner && !isPublic) {
            throw new SnippetNotFoundException(id);
        }

        return snippetMapper.toResponse(snippet);
    }

    @Transactional
    public SnippetResponse update(Long id, UpdateSnippetRequest request, String email) {
        Snippet snippet = snippetRepository.findByIdAndOwnerEmail(id, email)
                .orElseThrow(() -> new SnippetNotFoundException(id));

        if (request.getTitle() != null) snippet.setTitle(request.getTitle());
        if (request.getDescription() != null) snippet.setDescription(request.getDescription());
        if (request.getCode() != null) snippet.setCode(request.getCode());
        if (request.getLanguage() != null) snippet.setLanguage(request.getLanguage().toLowerCase());
        if (request.getVisibility() != null) snippet.setVisibility(request.getVisibility());
        if (request.getTags() != null) snippet.setTags(tagService.resolveTags(request.getTags()));

        return snippetMapper.toResponse(snippet);
    }

    @Transactional
    public void delete(Long id, String email) {
        Snippet snippet = snippetRepository.findByIdAndOwnerEmail(id, email)
                .orElseThrow(() -> new SnippetNotFoundException(id));

        commentRepository.deleteAllBySnippetId(id);
        starRepository.deleteAllBySnippetId(id);
        saveRepository.deleteAllBySnippetId(id);
        snippetRepository.delete(snippet);
    }

    public boolean isOwner(Long id, String email) {
        return snippetRepository.existsByIdAndOwnerEmail(id, email);
    }

    @Transactional
    public ShareResponse generateShareToken(Long id, String email) {
        Snippet snippet = snippetRepository.findByIdAndOwnerEmail(id, email)
                .orElseThrow(() -> new SnippetNotFoundException(id));

        if (snippet.getShareToken() != null) {
            throw new SnippetAlreadySharedException(id);
        }

        if (snippet.getVisibility() != Visibility.PUBLIC) {
            snippet.setVisibility(Visibility.PUBLIC);
        }

        String token = UUID.randomUUID().toString().replace("-", "");
        snippet.setShareToken(token);

        return new ShareResponse(snippet.getId(), token, "/public/snippets/" + token);
    }

    @Transactional
    public void revokeShareToken(Long id, String email) {
        Snippet snippet = snippetRepository.findByIdAndOwnerEmail(id, email)
                .orElseThrow(() -> new SnippetNotFoundException(id));

        if (snippet.getShareToken() == null) {
            throw new InvalidShareTokenException("none");
        }

        snippet.setShareToken(null);
    }

    @Transactional
    public SnippetResponse getByShareToken(String token) {
        Snippet snippet = snippetRepository.findWithDetailsByShareToken(token)
                .orElseThrow(() -> new InvalidShareTokenException(token));

        snippetRepository.incrementViewCount(snippet.getId());
        snippet.setViewCount(snippet.getViewCount() + 1);

        return snippetMapper.toResponse(snippet);
    }

    @Transactional
    public SnippetResponse getPublicSnippetById(Long id) {
        Snippet snippet = snippetRepository.findByIdWithDetails(id)
                .orElseThrow(() -> new SnippetNotFoundException(id));

        if (snippet.getVisibility() != Visibility.PUBLIC) {
            throw new SnippetNotFoundException(id);
        }

        snippetRepository.incrementViewCount(snippet.getId());
        snippet.setViewCount(snippet.getViewCount() + 1);

        return snippetMapper.toResponse(snippet);
    }
}