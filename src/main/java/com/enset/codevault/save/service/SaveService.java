package com.enset.codevault.save.service;

import com.enset.codevault.common.enums.Visibility;
import com.enset.codevault.exception.AlreadySavedException;
import com.enset.codevault.exception.NotSavedException;
import com.enset.codevault.exception.SnippetNotFoundException;
import com.enset.codevault.exception.UnauthorizedAccessException;
import com.enset.codevault.save.entity.Save;
import com.enset.codevault.save.repository.SaveRepository;
import com.enset.codevault.snippet.dto.SnippetResponse;
import com.enset.codevault.snippet.entity.Snippet;
import com.enset.codevault.snippet.mapper.SnippetMapper;
import com.enset.codevault.snippet.repository.SnippetRepository;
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
public class SaveService {

    private final SaveRepository saveRepository;
    private final SnippetRepository snippetRepository;
    private final UserRepository userRepository;
    private final SnippetMapper snippetMapper;

    @Transactional
    public void save(Long snippetId, String email) {
        User user = userRepository.findByEmail(email).orElseThrow();

        Snippet snippet = snippetRepository.findById(snippetId)
                .orElseThrow(() -> new SnippetNotFoundException(snippetId));

        if (snippet.getVisibility() != Visibility.PUBLIC) {
            throw new UnauthorizedAccessException("Cannot save a private snippet");
        }

        if (saveRepository.existsByUserAndSnippet(user, snippet)) {
            throw new AlreadySavedException(snippetId);
        }

        Save save = Save.builder()
                .user(user)
                .snippet(snippet)
                .build();

        saveRepository.save(save);
    }

    @Transactional
    public void unsave(Long snippetId, String email) {
        User user = userRepository.findByEmail(email).orElseThrow();

        Snippet snippet = snippetRepository.findById(snippetId)
                .orElseThrow(() -> new SnippetNotFoundException(snippetId));

        Save save = saveRepository.findByUserAndSnippet(user, snippet)
                .orElseThrow(() -> new NotSavedException(snippetId));

        saveRepository.delete(save);
    }

    public boolean isSaved(Long snippetId, String email) {
        User user = userRepository.findByEmail(email).orElseThrow();
        Snippet snippet = snippetRepository.findById(snippetId)
                .orElseThrow(() -> new SnippetNotFoundException(snippetId));
        return saveRepository.existsByUserAndSnippet(user, snippet);
    }

    public Page<SnippetResponse> getSavedSnippets(String email, Pageable pageable) {
        User user = userRepository.findByEmail(email).orElseThrow();
        return saveRepository.findSavedSnippetsByUser(user, pageable)
                .map(snippetMapper::toResponse);
    }
}