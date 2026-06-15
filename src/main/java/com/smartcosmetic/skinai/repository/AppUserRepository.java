package com.smartcosmetic.skinai.repository;

import com.smartcosmetic.skinai.model.AppUser;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface AppUserRepository extends JpaRepository<AppUser, Long> {
    boolean existsByEmail(String email);

    boolean existsByMobile(String mobile);

    Optional<AppUser> findByEmail(String email);

    Optional<AppUser> findByMobile(String mobile);
}
