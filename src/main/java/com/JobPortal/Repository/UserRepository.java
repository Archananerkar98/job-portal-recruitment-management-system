
package com.JobPortal.Repository;

import org.springframework.data.jpa.repository.JpaRepository;
import com.JobPortal.Entity.User;

public interface UserRepository extends JpaRepository<User, Long> {

    boolean existsByEmail(String email);

    User findByEmail(String email);
    
    long count();
}
