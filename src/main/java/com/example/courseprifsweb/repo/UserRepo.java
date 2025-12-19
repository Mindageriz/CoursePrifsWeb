package com.example.courseprifsweb.repo;

import com.example.courseprifsweb.model.User;
import org.springframework.data.jpa.repository.JpaRepository;

public interface UserRepo extends JpaRepository<User, Integer> {
    User getUserByLoginAndPassword(String login, String password);
}
