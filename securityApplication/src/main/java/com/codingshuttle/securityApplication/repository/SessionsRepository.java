package com.codingshuttle.securityApplication.repository;

import com.codingshuttle.securityApplication.entities.Sessions;
import com.codingshuttle.securityApplication.entities.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface SessionsRepository extends JpaRepository<Sessions, Long> {

    List<Sessions> findByUser(User user);

    Optional<Sessions> findByToken(String token);
}