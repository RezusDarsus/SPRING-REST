package com.rezi.rest.repository;

import com.rezi.rest.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.nio.channels.FileChannel;
import java.util.Optional;
@Repository
public interface UserRepo extends JpaRepository<User, Integer> {
    boolean existsByUserName(String generated);

    @Query("SELECT u FROM User u WHERE u.userName = :username")
    Optional<User> findByUsername(@Param("username")String username);
}
