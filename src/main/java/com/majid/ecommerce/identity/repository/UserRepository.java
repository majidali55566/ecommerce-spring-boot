package com.majid.ecommerce.identity.repository;

import com.majid.ecommerce.identity.entity.User;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface UserRepository extends JpaRepository<User, Long> {
       Optional<User> findUserByEmail(String email);

       @EntityGraph(attributePaths = {"roles"})
       @Query("select u from User u where u.email = :email")
      Optional<User> findByEmailWithRoles(@Param("email") String email);

    @EntityGraph(attributePaths = {"roles"})
    @Query("select u from User u where u.userId = :userId")
    Optional<User> findByIdWithRoles(@Param("userId") Long userId);
}
