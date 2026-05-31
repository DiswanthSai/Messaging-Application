package com.messagingsystem.repository;

import com.messagingsystem.entity.UserEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface UserRepo extends JpaRepository<UserEntity, Long> {

    Optional<UserEntity> findByPhoneNo(String phoneNo);

    // Loads the user and their credentials in one query so Spring Security can check the password hash
// without triggering lazy-load surprises during login.
    @Query("SELECT u FROM UserEntity u JOIN FETCH u.userCredentialsEntity WHERE u.phoneNo = :phone")
    Optional<UserEntity> findByPhoneNoWithCredentials(@Param("phone") String phoneNo);
}
