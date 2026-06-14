package com.enset.codevault.user.dto;

import com.enset.codevault.user.enums.Provider;
import com.enset.codevault.user.enums.Role;
import lombok.Builder;
import lombok.Getter;

import java.time.LocalDateTime;

/**
 * @author ELHAID Yousef
 **/
@Getter
@Builder
public class UserResponse {

    private Long id;
    private String email;
    private String username;
    private String displayName;
    private String avatarUrl;
    private Provider provider;
    private Role role;
    private boolean active;
    private LocalDateTime createdAt;
}