package com.enset.codevault.snippet.specification;

import com.enset.codevault.common.enums.Visibility;
import com.enset.codevault.snippet.entity.Snippet;
import com.enset.codevault.user.entity.User;
import jakarta.persistence.criteria.Join;
import jakarta.persistence.criteria.JoinType;
import org.springframework.data.jpa.domain.Specification;

import java.util.List;

/**
 * @author ELHAID Yousef
 **/
public class SnippetSpecification {

    private SnippetSpecification() {}

    public static Specification<Snippet> ownedBy(User owner) {
        return (root, query, cb) ->
                cb.equal(root.get("owner"), owner);
    }

    public static Specification<Snippet> hasLanguage(String language) {
        return (root, query, cb) ->
                language == null ? null
                        : cb.equal(root.get("language"), language.toLowerCase().trim());
    }

    public static Specification<Snippet> hasVisibility(Visibility visibility) {
        return (root, query, cb) ->
                visibility == null ? null
                        : cb.equal(root.get("visibility"), visibility);
    }

    public static Specification<Snippet> visibleToUser(User currentUser) {
        return (root, query, cb) -> cb.or(
                cb.equal(root.get("visibility"), Visibility.PUBLIC),
                cb.equal(root.get("owner"), currentUser)
        );
    }

    public static Specification<Snippet> containsKeyword(String keyword) {
        return (root, query, cb) -> {
            if (keyword == null || keyword.isBlank()) return null;
            String pattern = "%" + keyword.toLowerCase().trim() + "%";
            return cb.or(
                    cb.like(cb.lower(root.get("title")), pattern),
                    cb.like(cb.lower(root.get("description")), pattern),
                    cb.like(cb.lower(root.get("code")), pattern)
            );
        };
    }

    public static Specification<Snippet> hasAllTags(List<String> tagNames) {
        return (root, query, cb) -> {
            if (tagNames == null || tagNames.isEmpty()) return null;

            List<String> normalized = tagNames.stream()
                    .map(t -> t.toLowerCase().trim())
                    .filter(t -> !t.isBlank())
                    .distinct()
                    .toList();

            if (normalized.isEmpty()) return null;

            /*
             * For each required tag, we need a separate JOIN to snippet_tags/tags.
             * One JOIN per tag gives us AND semantics:
             *   snippet must have tag A AND tag B AND tag C
             *
             * A single JOIN with IN(...) would give OR semantics and
             * would also produce duplicate rows.
             */
            var predicates = normalized.stream()
                    .map(tagName -> {
                        Join<Object, Object> tagJoin = root.join("tags", JoinType.INNER);
                        return cb.equal(tagJoin.get("name"), tagName);
                    })
                    .toList();

            query.distinct(true);

            return cb.and(predicates.toArray(new jakarta.persistence.criteria.Predicate[0]));
        };
    }

    public static Specification<Snippet> isPublic() {
        return (root, query, cb) ->
                cb.equal(root.get("visibility"), Visibility.PUBLIC);
    }
}