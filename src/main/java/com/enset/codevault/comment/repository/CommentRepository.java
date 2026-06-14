package com.enset.codevault.comment.repository;

import com.enset.codevault.comment.entity.Comment;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

/**
 * @author ELHAID Yousef
 **/
public interface CommentRepository extends JpaRepository<Comment, Long> {

    @EntityGraph(attributePaths = {"author", "replies", "replies.author"})
    @Query("SELECT c FROM Comment c WHERE c.snippet.id = :snippetId AND c.parent IS NULL ORDER BY c.createdAt ASC")
    Page<Comment> findTopLevelBySnippetId(@Param("snippetId") Long snippetId, Pageable pageable);

    boolean existsByIdAndAuthorEmail(Long id, String email);

    @Modifying
    @Query("UPDATE Comment c SET c.starCount = c.starCount + 1 WHERE c.id = :id")
    void incrementStarCount(@Param("id") Long id);

    @Modifying
    @Query("UPDATE Comment c SET c.starCount = c.starCount - 1 WHERE c.id = :id AND c.starCount > 0")
    void decrementStarCount(@Param("id") Long id);

    @Modifying
    @Query("DELETE FROM Comment c WHERE c.snippet.id = :snippetId")
    void deleteAllBySnippetId(@Param("snippetId") Long snippetId);
}