package com.example.courseprifsweb.repo;

import com.example.courseprifsweb.model.BasicUser;
import org.springframework.data.jpa.repository.JpaRepository;

public interface BasicUserRepo extends JpaRepository<BasicUser, Integer> {
}
