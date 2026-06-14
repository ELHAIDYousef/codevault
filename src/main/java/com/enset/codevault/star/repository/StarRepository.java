package com.enset.codevault.star.repository;

import com.enset.codevault.snippet.entity.Snippet;
import com.enset.codevault.star.entity.Star;
import com.enset.codevault.user.entity.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

/**
 * @author ELHAID Yousef
 **/
public interface StarRepository extends JpaRepository<Star, Long> {

    Optional<Star> findByUserAndSnippet(User user, Snippet snippet);

    boolean existsByUserAndSnippet(User user, Snippet snippet);

    @Query("""
            SELECT s.snippet FROM Star s
            WHERE s.user = :user
            ORDER BY s.createdAt DESC
            """)
    Page<Snippet> findStarredSnippetsByUser(@Param("user") User user, Pageable pageable);

    @Modifying
    @Query("DELETE FROM Star s WHERE s.snippet.id = :snippetId")
    void deleteAllBySnippetId(@Param("snippetId") Long snippetId);
}