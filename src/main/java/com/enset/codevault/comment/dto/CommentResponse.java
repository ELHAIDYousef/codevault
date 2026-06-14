package com.enset.codevault.comment.dto;

import com.enset.codevault.comment.enums.CommentType;
import lombok.Builder;
import lombok.Getter;

import java.time.LocalDateTime;
import java.util.List;

/**
 * @author ELHAID Yousef
 **/
@Getter
@Builder
public class CommentResponse {

    private Long id;
    private String content;
    private CommentType type;
    private String suggestedCode;
    private String suggestedLanguage;
    private String suggestedDescription;
    private int starCount;
    private AuthorResponse author;
    private AuthorResponse taggedUser;
    private List<CommentResponse> replies;
    private Long snippetId;
    private Long parentId;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}