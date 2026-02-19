package com.expense.smart_expense.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import com.expense.smart_expense.entity.User;

import java.util.Optional;

public interface UserRepository extends JpaRepository<User, Long> {

    Optional<User> findByUsername(String username);

}
