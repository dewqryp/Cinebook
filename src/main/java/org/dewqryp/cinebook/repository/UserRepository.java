package org.dewqryp.cinebook.repository;

import org.dewqryp.cinebook.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;

public interface UserRepository extends JpaRepository<User, Long> {
}
