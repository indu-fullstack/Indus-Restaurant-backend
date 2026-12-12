
package com.example.indus.Repository;

import com.example.indus.Entity.User;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface UserRepository extends JpaRepository<User, Long> {

    Optional<User> findByEmail(String email);

    boolean existsByEmail(String email);

    boolean existsByMobileNo(String mobileNo);

    // Check whether an admin already exists
    boolean existsByRole(String role);
}
