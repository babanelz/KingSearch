package com.kingsearch.supreme;

import com.kingsearch.supreme.model.User;
import org.springframework.data.jpa.repository.JpaRepository;

public interface UserRepository extends JpaRepository<User, Long> {

    User findByEmail(String email);

    boolean existsByEmailIgnoreCase(String email);

}