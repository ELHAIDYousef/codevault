package com.enset.codevault.user.service;

import com.enset.codevault.common.enums.Visibility;
import com.enset.codevault.exception.UserNotFoundException;
import com.enset.codevault.snippet.dto.SnippetResponse;
import com.enset.codevault.snippet.entity.Snippet;
import com.enset.codevault.snippet.mapper.SnippetMapper;
import com.enset.codevault.snippet.repository.SnippetRepository;
import com.enset.codevault.user.dto.AvatarUpdateRequest;
import com.enset.codevault.user.dto.UpdateProfileRequest;
import com.enset.codevault.user.dto.UserProfileResponse;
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
public class UserService {

    private final UserRepository userRepository;
    private final SnippetRepository snippetRepository;
    private final SnippetMapper snippetMapper;

    public UserProfileResponse getProfileByUsername(String username) {
        User user = userRepository.findWithWebsitesByUsername(username)
                .orElseThrow(() -> new UserNotFoundException(username));
        return buildProfile(user);
    }

    public UserProfileResponse getMyProfile(String email) {
        User user = userRepository.findWithWebsitesByEmail(email).orElseThrow();
        return buildProfile(user);
    }

    @Transactional
    public UserProfileResponse updateProfile(String email, UpdateProfileRequest request) {
        User user = userRepository.findByEmail(email).orElseThrow();

        if (request.getDisplayName() != null) user.setDisplayName(request.getDisplayName());
        if (request.getBio() != null) user.setBio(request.getBio());
        if (request.getLocation() != null) user.setLocation(request.getLocation());
        if (request.getWebsites() != null) user.setWebsites(request.getWebsites());

        return buildProfile(user);
    }

    @Transactional
    public UserProfileResponse updateAvatar(String email, String avatarUrl) {
        User user = userRepository.findWithWebsitesByEmail(email).orElseThrow();
        user.setAvatarUrl(avatarUrl);
        return buildProfile(user);
    }

    public Page<SnippetResponse> getUserPublicSnippets(String username, Pageable pageable) {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new UserNotFoundException(username));
        return snippetRepository.findByOwnerAndVisibility(user, Visibility.PUBLIC, pageable)
                .map(snippetMapper::toResponse);
    }

    private UserProfileResponse buildProfile(User user) {
        long publicSnippetCount = snippetRepository
                .countByOwnerAndVisibility(user, Visibility.PUBLIC);

        Long starSum = snippetRepository
                .sumStarCountByOwnerAndVisibility(user, Visibility.PUBLIC);
        long totalStarsReceived = starSum != null ? starSum : 0L;

        return UserProfileResponse.builder()
                .id(user.getId())
                .username(user.getUsername())
                .displayName(user.getDisplayName())
                .bio(user.getBio())
                .avatarUrl(user.getAvatarUrl())
                .websites(user.getWebsites())
                .location(user.getLocation())
                .createdAt(user.getCreatedAt())
                .publicSnippetCount(publicSnippetCount)
                .totalStarsReceived(totalStarsReceived)
                .build();
    }
}