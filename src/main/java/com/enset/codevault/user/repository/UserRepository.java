package com.enset.codevault.user.repository;

import com.enset.codevault.user.entity.User;
import com.enset.codevault.user.enums.Provider;
import org.springframework.data.jpa.repository.JpaRepository;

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
}