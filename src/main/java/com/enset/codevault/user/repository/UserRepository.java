package com.enset.codevault.user.repository;

import com.enset.codevault.user.entity.User;
import com.enset.codevault.user.enums.Provider;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

/**
 * @author ELHAID Yousef
 **/
public interface UserRepository extends JpaRepository<User, Long> {

    Optional<User> findByEmail(String email);

    Optional<User> findByUsername(String username);

    boolean existsByEmail(String email);

    boolean existsByUsername(String username);

    Optional<User> findByProviderAndProviderId(Provider provider, String providerId);

    @Query("""
        SELECT u FROM User u
        WHERE (:email IS NULL OR u.email LIKE %:email%)
        AND   (:role IS NULL OR u.role = :role)
        AND   (:active IS NULL OR u.active = :active)
        ORDER BY u.createdAt DESC
        """)
    Page<User> findWithFilters(
            @Param("email") String email,
            @Param("role") com.enset.codevault.user.enums.Role role,
            @Param("active") Boolean active,
            Pageable pageable
    );

    Optional<User> findByIdAndActiveTrue(Long id);

    @EntityGraph(attributePaths = {"websites"})
    Optional<User> findWithWebsitesByEmail(String email);

    @EntityGraph(attributePaths = {"websites"})
    Optional<User> findWithWebsitesByUsername(String username);

}