package com.enset.codevault.star.service;

import com.enset.codevault.common.enums.Visibility;
import com.enset.codevault.exception.AlreadyStaredException;
import com.enset.codevault.exception.NotStaredException;
import com.enset.codevault.exception.SnippetNotFoundException;
import com.enset.codevault.exception.UnauthorizedAccessException;
import com.enset.codevault.snippet.dto.SnippetResponse;
import com.enset.codevault.snippet.entity.Snippet;
import com.enset.codevault.snippet.mapper.SnippetMapper;
import com.enset.codevault.snippet.repository.SnippetRepository;
import com.enset.codevault.star.entity.Star;
import com.enset.codevault.star.repository.StarRepository;
import com.enset.codevault.user.entity.User;
import com.enset.codevault.user.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * @author ELHAID Yousef
 **/
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class StarService {

    private final StarRepository starRepository;
    private final SnippetRepository snippetRepository;
    private final UserRepository userRepository;
    private final SnippetMapper snippetMapper;

    @Transactional
    public void star(Long snippetId, String email) {
        User user = userRepository.findByEmail(email).orElseThrow();

        Snippet snippet = snippetRepository.findById(snippetId)
                .orElseThrow(() -> new SnippetNotFoundException(snippetId));

        if (snippet.getVisibility() != Visibility.PUBLIC) {
            throw new UnauthorizedAccessException("Cannot star a private snippet");
        }

        if (snippet.getOwner().getEmail().equals(email)) {
            throw new UnauthorizedAccessException("Cannot star your own snippet");
        }

        if (starRepository.existsByUserAndSnippet(user, snippet)) {
            throw new AlreadyStaredException(snippetId);
        }

        Star star = Star.builder()
                .user(user)
                .snippet(snippet)
                .build();

        starRepository.save(star);
        snippetRepository.incrementStarCount(snippetId);
        snippet.setStarCount(snippet.getStarCount() + 1);
    }

    @Transactional
    public void unstar(Long snippetId, String email) {
        User user = userRepository.findByEmail(email).orElseThrow();

        Snippet snippet = snippetRepository.findById(snippetId)
                .orElseThrow(() -> new SnippetNotFoundException(snippetId));

        Star star = starRepository.findByUserAndSnippet(user, snippet)
                .orElseThrow(() -> new NotStaredException(snippetId));

        starRepository.delete(star);
        snippetRepository.decrementStarCount(snippetId);
    }

    public boolean isStarred(Long snippetId, String email) {
        User user = userRepository.findByEmail(email).orElseThrow();
        Snippet snippet = snippetRepository.findById(snippetId)
                .orElseThrow(() -> new SnippetNotFoundException(snippetId));
        return starRepository.existsByUserAndSnippet(user, snippet);
    }

    public Page<SnippetResponse> getStarredSnippets(String email, Pageable pageable) {
        User user = userRepository.findByEmail(email).orElseThrow();
        return starRepository.findStarredSnippetsByUser(user, pageable)
                .map(snippetMapper::toResponse);
    }
}