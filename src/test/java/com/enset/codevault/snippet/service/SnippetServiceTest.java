package com.enset.codevault.snippet.service;

import com.enset.codevault.common.enums.Visibility;
import com.enset.codevault.exception.SnippetNotFoundException;
import com.enset.codevault.snippet.dto.SnippetResponse;
import com.enset.codevault.snippet.entity.Snippet;
import com.enset.codevault.snippet.mapper.SnippetMapper;
import com.enset.codevault.snippet.repository.SnippetRepository;
import com.enset.codevault.tag.service.TagService;
import com.enset.codevault.user.entity.User;
import com.enset.codevault.user.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.ArrayList;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.when;

/**
 * @author ELHAID Yousef
 **/
@ExtendWith(MockitoExtension.class)
class SnippetServiceTest {

    @Mock SnippetRepository snippetRepository;
    @Mock UserRepository userRepository;
    @Mock TagService tagService;
    @Mock SnippetMapper snippetMapper;

    @InjectMocks SnippetService snippetService;

    private User owner;
    private Snippet publicSnippet;
    private Snippet privateSnippet;

    @BeforeEach
    void setUp() {
        owner = User.builder()
                .id(1L)
                .email("owner@test.com")
                .username("owner")
                .build();

        publicSnippet = Snippet.builder()
                .id(1L)
                .title("Public Snippet")
                .code("code")
                .language("java")
                .visibility(Visibility.PUBLIC)
                .owner(owner)
                .tags(new ArrayList<>())
                .build();

        privateSnippet = Snippet.builder()
                .id(2L)
                .title("Private Snippet")
                .code("code")
                .language("java")
                .visibility(Visibility.PRIVATE)
                .owner(owner)
                .tags(new ArrayList<>())
                .build();
    }

    @Test
    void getById_ownerCanViewPrivateSnippet() {
        when(snippetRepository.findByIdWithDetails(2L))
                .thenReturn(Optional.of(privateSnippet));
        SnippetResponse expected = SnippetResponse.builder().id(2L).build();
        when(snippetMapper.toResponse(privateSnippet)).thenReturn(expected);

        SnippetResponse result = snippetService.getById(2L, "owner@test.com");

        assertThat(result.getId()).isEqualTo(2L);
    }

    @Test
    void getById_nonOwnerCannotViewPrivateSnippet() {
        when(snippetRepository.findByIdWithDetails(2L))
                .thenReturn(Optional.of(privateSnippet));

        assertThrows(SnippetNotFoundException.class,
                () -> snippetService.getById(2L, "other@test.com"));
    }

    @Test
    void getById_nonOwnerCanViewPublicSnippet() {
        when(snippetRepository.findByIdWithDetails(1L))
                .thenReturn(Optional.of(publicSnippet));
        SnippetResponse expected = SnippetResponse.builder().id(1L).build();
        when(snippetMapper.toResponse(publicSnippet)).thenReturn(expected);

        SnippetResponse result = snippetService.getById(1L, "other@test.com");

        assertThat(result.getId()).isEqualTo(1L);
    }

    @Test
    void getById_throwsNotFound_whenSnippetDoesNotExist() {
        when(snippetRepository.findByIdWithDetails(99L))
                .thenReturn(Optional.empty());

        assertThrows(SnippetNotFoundException.class,
                () -> snippetService.getById(99L, "owner@test.com"));
    }

    @Test
    void isOwner_returnsTrue_whenUserOwnsSnippet() {
        when(snippetRepository.existsByIdAndOwnerEmail(1L, "owner@test.com"))
                .thenReturn(true);

        assertThat(snippetService.isOwner(1L, "owner@test.com")).isTrue();
    }

    @Test
    void isOwner_returnsFalse_whenUserDoesNotOwnSnippet() {
        when(snippetRepository.existsByIdAndOwnerEmail(1L, "other@test.com"))
                .thenReturn(false);

        assertThat(snippetService.isOwner(1L, "other@test.com")).isFalse();
    }
}