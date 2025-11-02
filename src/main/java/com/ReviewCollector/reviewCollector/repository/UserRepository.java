package com.ReviewCollector.reviewCollector.repository;

import com.ReviewCollector.reviewCollector.model.User;
import org.springframework.data.jpa.repository.JpaRepository;

public interface UserRepository extends JpaRepository<User, Long> {
}
