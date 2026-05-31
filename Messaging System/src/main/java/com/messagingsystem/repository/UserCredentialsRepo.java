package com.messagingsystem.repository;

import com.messagingsystem.entity.UserCredentialsEntity;
import org.springframework.data.jpa.repository.JpaRepository;

public interface UserCredentialsRepo extends JpaRepository<UserCredentialsEntity,Long> {
}
