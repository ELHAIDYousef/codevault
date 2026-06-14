package com.enset.codevault.snippet.repository;

import com.enset.codevault.snippet.entity.Snippet;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import com.enset.codevault.common.enums.Visibility;
import com.enset.codevault.user.entity.User;

import java.util.Optional;

/**
 * @author ELHAID Yousef
 **/
public interface SnippetRepository extends JpaRepository<Snippet, Long>,
        JpaSpecificationExecutor<Snippet> {

    @EntityGraph(attributePaths = {"owner", "tags"})
    Optional<Snippet> findByIdAndOwnerEmail(Long id, String email);

    boolean existsByIdAndOwnerEmail(Long id, String email);

    @Modifying
    @Query("UPDATE Snippet s SET s.viewCount = s.viewCount + 1 WHERE s.id = :id")
    void incrementViewCount(@Param("id") Long id);

    @Modifying
    @Query("UPDATE Snippet s SET s.starCount = s.starCount + 1 WHERE s.id = :id")
    void incrementStarCount(@Param("id") Long id);

    @Modifying
    @Query("UPDATE Snippet s SET s.starCount = s.starCount - 1 WHERE s.id = :id AND s.starCount > 0")
    void decrementStarCount(@Param("id") Long id);

    @Modifying
    @Query("UPDATE Snippet s SET s.commentCount = s.commentCount + 1 WHERE s.id = :id")
    void incrementCommentCount(@Param("id") Long id);

    @EntityGraph(attributePaths = {"owner", "tags"})
    @Query("SELECT s FROM Snippet s WHERE s.id = :id")
    Optional<Snippet> findByIdWithDetails(@Param("id") Long id);

    Optional<Snippet> findByShareToken(String shareToken);

    @EntityGraph(attributePaths = {"owner", "tags"})
    Optional<Snippet> findWithDetailsByShareToken(String shareToken);

    @Modifying
    @Query("UPDATE Snippet s SET s.commentCount = s.commentCount - 1 WHERE s.id = :id AND s.commentCount > 0")
    void decrementCommentCount(@Param("id") Long id);

    @EntityGraph(attributePaths = {"owner", "tags"})
    Page<Snippet> findByOwnerAndVisibility(User owner, Visibility visibility, Pageable pageable);

    long countByOwnerAndVisibility(User owner, Visibility visibility);

    @Query("SELECT SUM(s.starCount) FROM Snippet s WHERE s.owner = :owner AND s.visibility = :visibility")
    Long sumStarCountByOwnerAndVisibility(
            @Param("owner") User owner,
            @Param("visibility") Visibility visibility);
}