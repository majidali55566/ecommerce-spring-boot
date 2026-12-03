package com.majid.ecommerce.identity.repository;

import com.majid.ecommerce.identity.entity.User;
import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface UserRepository extends CrudRepository<User, Long> {
       Optional<User> findUserByEmail(String email);

    boolean existsByEmail(String email);
}
