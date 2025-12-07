package org.example.rideshare.repository;

import org.springframework.data.mongodb.repository.MongoRepository;
import org.example.rideshare.model.User;

import java.util.Optional;

public interface UserRepository extends MongoRepository<User, String> {
    Optional<User> findByUsername(String username);

    boolean existsByUsername(String username);
}
