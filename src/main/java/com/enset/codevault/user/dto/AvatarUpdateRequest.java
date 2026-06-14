package com.enset.codevault.user.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.Setter;

/**
 * @author ELHAID Yousef
 **/
@Getter
@Setter
public class AvatarUpdateRequest {

    @NotBlank(message = "Avatar URL is required")
    private String avatarUrl;
}