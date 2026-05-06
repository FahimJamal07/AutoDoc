package com.autodoc.repository;

import com.autodoc.entity.User;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface UserRepository extends JpaRepository<User, Long> {
    Optional<User> findByEmailAndDeletedAtIsNull(String email);

    Optional<User> findByAuthProviderAndProviderSubjectAndDeletedAtIsNull(String authProvider, String providerSubject);
}
