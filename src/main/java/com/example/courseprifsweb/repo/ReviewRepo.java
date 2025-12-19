package com.example.courseprifsweb.repo;

import com.example.courseprifsweb.model.Review;
import com.example.courseprifsweb.model.ReviewType;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface ReviewRepo extends JpaRepository<Review, Integer> {
    Optional<Review> findByFoodOrderIdAndType(Integer foodOrderId, ReviewType type);
    List<Review> findByFeedbackUserIdAndType(Integer feedbackUserId, ReviewType type);
}
