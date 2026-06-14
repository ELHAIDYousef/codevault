package com.enset.codevault.comment.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

/**
 * @author ELHAID Yousef
 **/
@Getter
@Setter
public class CreateReplyRequest {

    @NotBlank(message = "Reply content is required")
    @Size(max = 5000, message = "Reply cannot exceed 5000 characters")
    private String content;
    private Long taggedUserId;
}