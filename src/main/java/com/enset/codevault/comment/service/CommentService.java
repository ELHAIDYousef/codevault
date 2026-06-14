package com.enset.codevault.comment.service;

import com.enset.codevault.comment.dto.CommentResponse;
import com.enset.codevault.comment.dto.CreateCommentRequest;
import com.enset.codevault.comment.dto.CreateReplyRequest;
import com.enset.codevault.comment.entity.Comment;
import com.enset.codevault.comment.enums.CommentType;
import com.enset.codevault.comment.mapper.CommentMapper;
import com.enset.codevault.comment.repository.CommentRepository;
import com.enset.codevault.common.enums.Visibility;
import com.enset.codevault.exception.CannotReplyToReplyException;
import com.enset.codevault.exception.CommentNotFoundException;
import com.enset.codevault.exception.SnippetNotFoundException;
import com.enset.codevault.exception.UnauthorizedAccessException;
import com.enset.codevault.snippet.entity.Snippet;
import com.enset.codevault.snippet.repository.SnippetRepository;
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
public class CommentService {

    private final CommentRepository commentRepository;
    private final SnippetRepository snippetRepository;
    private final UserRepository userRepository;
    private final CommentMapper commentMapper;

    public Page<CommentResponse> getComments(Long snippetId, Pageable pageable) {
        if (!snippetRepository.existsById(snippetId)) {
            throw new SnippetNotFoundException(snippetId);
        }
        return commentRepository.findTopLevelBySnippetId(snippetId, pageable)
                .map(commentMapper::toResponse);
    }

    @Transactional
    public CommentResponse addComment(Long snippetId, CreateCommentRequest request, String email) {
        Snippet snippet = snippetRepository.findById(snippetId)
                .orElseThrow(() -> new SnippetNotFoundException(snippetId));

        if (snippet.getVisibility() != Visibility.PUBLIC) {
            throw new UnauthorizedAccessException("Cannot comment on a private snippet");
        }

        User author = userRepository.findByEmail(email).orElseThrow();

        CommentType type = request.getType() != null ? request.getType() : CommentType.TEXT;

        Comment comment = Comment.builder()
                .content(request.getContent())
                .type(type)
                .suggestedCode(type == CommentType.CODE_SUGGESTION ? request.getSuggestedCode() : null)
                .suggestedLanguage(type == CommentType.CODE_SUGGESTION ? request.getSuggestedLanguage() : null)
                .suggestedDescription(type == CommentType.CODE_SUGGESTION ? request.getSuggestedDescription() : null)
                .snippet(snippet)
                .author(author)
                .build();

        commentRepository.save(comment);
        snippetRepository.incrementCommentCount(snippet.getId());

        return commentMapper.toResponse(comment);
    }

    @Transactional
    public CommentResponse addReply(Long snippetId, Long commentId,
                                    CreateReplyRequest request, String email) {
        Snippet snippet = snippetRepository.findById(snippetId)
                .orElseThrow(() -> new SnippetNotFoundException(snippetId));

        if (snippet.getVisibility() != Visibility.PUBLIC) {
            throw new UnauthorizedAccessException("Cannot comment on a private snippet");
        }

        Comment parent = commentRepository.findById(commentId)
                .orElseThrow(() -> new CommentNotFoundException(commentId));

        if (parent.getParent() != null) {
            throw new CannotReplyToReplyException();
        }

        User author = userRepository.findByEmail(email).orElseThrow();

        User taggedUser = null;
        if (request.getTaggedUserId() != null) {
            taggedUser = userRepository.findById(request.getTaggedUserId())
                    .orElse(null);
        }

        Comment reply = Comment.builder()
                .content(request.getContent())
                .type(CommentType.TEXT)
                .snippet(snippet)
                .author(author)
                .parent(parent)
                .taggedUser(taggedUser)
                .build();

        commentRepository.save(reply);
        snippetRepository.incrementCommentCount(snippet.getId());

        return commentMapper.toResponse(reply);
    }

    @Transactional
    public CommentResponse updateComment(Long commentId, String content, String email) {
        Comment comment = commentRepository.findById(commentId)
                .orElseThrow(() -> new CommentNotFoundException(commentId));

        if (!comment.getAuthor().getEmail().equals(email)) {
            throw new UnauthorizedAccessException("You can only edit your own comments");
        }

        comment.setContent(content);
        return commentMapper.toResponse(comment);
    }

    @Transactional
    public void deleteComment(Long commentId, String email, boolean isAdmin) {
        Comment comment = commentRepository.findById(commentId)
                .orElseThrow(() -> new CommentNotFoundException(commentId));

        if (!isAdmin && !comment.getAuthor().getEmail().equals(email)) {
            throw new UnauthorizedAccessException("You can only delete your own comments");
        }

        snippetRepository.decrementStarCount(comment.getSnippet().getId());
        snippetRepository.decrementCommentCount(comment.getSnippet().getId());
        commentRepository.delete(comment);
    }

    @Transactional
    public void starComment(Long commentId, String email) {
        Comment comment = commentRepository.findById(commentId)
                .orElseThrow(() -> new CommentNotFoundException(commentId));

        if (comment.getAuthor().getEmail().equals(email)) {
            throw new UnauthorizedAccessException("Cannot star your own comment");
        }

        commentRepository.incrementStarCount(commentId);
        comment.setStarCount(comment.getStarCount() + 1);
    }

    @Transactional
    public void unstarComment(Long commentId, String email) {
        commentRepository.findById(commentId)
                .orElseThrow(() -> new CommentNotFoundException(commentId));

        commentRepository.decrementStarCount(commentId);
    }

    public boolean isAuthor(Long commentId, String email) {
        return commentRepository.existsByIdAndAuthorEmail(commentId, email);
    }
}