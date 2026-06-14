package com.enset.codevault.user.controller;

import com.enset.codevault.snippet.dto.SnippetResponse;
import com.enset.codevault.user.dto.AvatarUpdateRequest;
import com.enset.codevault.user.dto.UpdateProfileRequest;
import com.enset.codevault.user.dto.UserProfileResponse;
import com.enset.codevault.user.service.UserService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

/**
 * @author ELHAID Yousef
 **/
@RestController
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;

    @GetMapping("/api/users/{username}")
    public UserProfileResponse getProfile(@PathVariable String username) {
        return userService.getProfileByUsername(username);
    }

    @GetMapping("/api/users/{username}/snippets")
    public Page<SnippetResponse> getUserSnippets(
            @PathVariable String username,
            @PageableDefault(size = 10, sort = "createdAt",
                    direction = Sort.Direction.DESC) Pageable pageable) {
        return userService.getUserPublicSnippets(username, pageable);
    }

    @GetMapping("/api/me/profile")
    public UserProfileResponse getMyProfile(
            @AuthenticationPrincipal UserDetails userDetails) {
        return userService.getMyProfile(userDetails.getUsername());
    }

    @PutMapping("/api/me/profile")
    public UserProfileResponse updateProfile(
            @Valid @RequestBody UpdateProfileRequest request,
            @AuthenticationPrincipal UserDetails userDetails) {
        return userService.updateProfile(userDetails.getUsername(), request);
    }

    @PatchMapping("/api/me/avatar")
    public UserProfileResponse updateAvatar(
            @Valid @RequestBody AvatarUpdateRequest request,
            @AuthenticationPrincipal UserDetails userDetails) {
        return userService.updateAvatar(userDetails.getUsername(), request.getAvatarUrl());
    }
}