package com.enset.codevault.collection.repository;

import com.enset.codevault.collection.entity.Collection;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

/**
 * @author ELHAID Yousef
 **/
public interface CollectionRepository extends JpaRepository<Collection, Long> {

    @EntityGraph(attributePaths = {"owner"})
    List<Collection> findAllByOwnerEmail(String email);

    @EntityGraph(attributePaths = {"owner", "snippets", "snippets.owner"})
    Optional<Collection> findWithDetailsByIdAndOwnerEmail(Long id, String email);

    @EntityGraph(attributePaths = {"owner", "snippets", "snippets.owner"})
    Optional<Collection> findWithDetailsByShareToken(String shareToken);

    boolean existsByIdAndOwnerEmail(Long id, String email);

    @Query("SELECT COUNT(s) > 0 FROM Collection c JOIN c.snippets s WHERE c.id = :collectionId AND s.id = :snippetId")
    boolean snippetExistsInCollection(
            @Param("collectionId") Long collectionId,
            @Param("snippetId") Long snippetId);
}