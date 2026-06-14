package com.enset.codevault.comment.controller;

import com.enset.codevault.comment.dto.CommentResponse;
import com.enset.codevault.comment.dto.CreateCommentRequest;
import com.enset.codevault.comment.dto.CreateReplyRequest;
import com.enset.codevault.comment.service.CommentService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

/**
 * @author ELHAID Yousef
 **/
@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class CommentController {

    private final CommentService commentService;

    @GetMapping("/snippets/{snippetId}/comments")
    public Page<CommentResponse> getComments(
            @PathVariable Long snippetId,
            @PageableDefault(size = 20, sort = "createdAt",
                    direction = Sort.Direction.ASC) Pageable pageable) {
        return commentService.getComments(snippetId, pageable);
    }

    @PostMapping("/snippets/{snippetId}/comments")
    @ResponseStatus(HttpStatus.CREATED)
    public CommentResponse addComment(
            @PathVariable Long snippetId,
            @Valid @RequestBody CreateCommentRequest request,
            @AuthenticationPrincipal UserDetails userDetails) {
        return commentService.addComment(snippetId, request, userDetails.getUsername());
    }

    @PostMapping("/comments/{commentId}/replies")
    @ResponseStatus(HttpStatus.CREATED)
    public CommentResponse addReply(
            @PathVariable Long commentId,
            @RequestParam Long snippetId,
            @Valid @RequestBody CreateReplyRequest request,
            @AuthenticationPrincipal UserDetails userDetails) {
        return commentService.addReply(snippetId, commentId, request, userDetails.getUsername());
    }

    @PutMapping("/comments/{commentId}")
    @PreAuthorize("@commentService.isAuthor(#commentId, authentication.principal.username)")
    public CommentResponse updateComment(
            @PathVariable Long commentId,
            @RequestBody String content,
            @AuthenticationPrincipal UserDetails userDetails) {
        return commentService.updateComment(commentId, content, userDetails.getUsername());
    }

    @DeleteMapping("/comments/{commentId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteComment(
            @PathVariable Long commentId,
            @AuthenticationPrincipal UserDetails userDetails) {
        boolean isAdmin = userDetails.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN"));
        commentService.deleteComment(commentId, userDetails.getUsername(), isAdmin);
    }

    @PostMapping("/comments/{commentId}/star")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void starComment(
            @PathVariable Long commentId,
            @AuthenticationPrincipal UserDetails userDetails) {
        commentService.starComment(commentId, userDetails.getUsername());
    }

    @DeleteMapping("/comments/{commentId}/star")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void unstarComment(
            @PathVariable Long commentId,
            @AuthenticationPrincipal UserDetails userDetails) {
        commentService.unstarComment(commentId, userDetails.getUsername());
    }
}