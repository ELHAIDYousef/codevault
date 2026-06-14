package com.enset.codevault.comment.dto;

import com.enset.codevault.comment.enums.CommentType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

/**
 * @author ELHAID Yousef
 **/
@Getter
@Setter
public class CreateCommentRequest {

    @NotBlank(message = "Comment content is required")
    @Size(max = 5000, message = "Comment cannot exceed 5000 characters")
    private String content;

    private CommentType type;

    private String suggestedCode;

    @Size(max = 50)
    private String suggestedLanguage;

    @Size(max = 500)
    private String suggestedDescription;
}