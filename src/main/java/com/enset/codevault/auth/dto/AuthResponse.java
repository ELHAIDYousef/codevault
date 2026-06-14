package com.enset.codevault.auth.dto;

import lombok.Builder;
import lombok.Getter;

/**
 * @author ELHAID Yousef
 **/
@Getter
@Builder
public class AuthResponse {

    private String accessToken;
    private String refreshToken;

    @Builder.Default
    private String tokenType = "Bearer";
}