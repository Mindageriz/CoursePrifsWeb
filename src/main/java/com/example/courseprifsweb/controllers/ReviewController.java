package com.example.courseprifsweb.controllers;

import com.example.courseprifsweb.dto.PostReviewRequest;
import com.example.courseprifsweb.dto.ReviewDTO;
import com.example.courseprifsweb.model.*;
import com.example.courseprifsweb.repo.BasicUserRepo;
import com.example.courseprifsweb.repo.FoodOrderRepo;
import com.example.courseprifsweb.repo.ReviewRepo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/reviews")
public class ReviewController {

    @Autowired private ReviewRepo reviewRepo;
    @Autowired private FoodOrderRepo foodOrderRepo;
    @Autowired private BasicUserRepo basicUserRepo;


    @PostMapping("/foodOrder/{orderId}/food")
    public ReviewDTO upsertFoodReview(@PathVariable int orderId, @RequestBody PostReviewRequest req) {
        validateReq(req);

        FoodOrder order = foodOrderRepo.findById(orderId)
                .orElseThrow(() -> new RuntimeException("Order not found"));

        BasicUser buyer = basicUserRepo.findById(req.commentOwnerId)
                .orElseThrow(() -> new RuntimeException("Buyer not found"));

        if (order.getBuyer() == null || order.getBuyer().getId() != buyer.getId()) {
            throw new RuntimeException("Only order buyer can review food");
        }

        BasicUser restaurantUser = (BasicUser) order.getRestaurant();
        if (restaurantUser == null) throw new RuntimeException("Restaurant missing");

        Review review = reviewRepo.findByFoodOrderIdAndType(orderId, ReviewType.FOOD)
                .orElse(new Review());

        review.setType(ReviewType.FOOD);
        review.setFoodOrder(order);
        review.setCommentOwner(buyer);
        review.setFeedbackUser(restaurantUser);
        review.setRating(req.rating);
        review.setReviewText(req.reviewText);

        review = reviewRepo.save(review);
        return toDto(review);
    }

    @PostMapping("/foodOrder/{orderId}/delivery")
    public ReviewDTO upsertDeliveryReview(@PathVariable int orderId, @RequestBody PostReviewRequest req) {
        validateReq(req);

        FoodOrder order = foodOrderRepo.findById(orderId)
                .orElseThrow(() -> new RuntimeException("Order not found"));

        BasicUser buyer = basicUserRepo.findById(req.commentOwnerId)
                .orElseThrow(() -> new RuntimeException("Buyer not found"));

        if (order.getBuyer() == null || order.getBuyer().getId() != buyer.getId()) {
            throw new RuntimeException("Only order buyer can review delivery");
        }

        if (order.getDriver() == null) throw new RuntimeException("Driver missing");

        Review review = reviewRepo.findByFoodOrderIdAndType(orderId, ReviewType.DELIVERY)
                .orElse(new Review());

        review.setType(ReviewType.DELIVERY);
        review.setFoodOrder(order);
        review.setCommentOwner(buyer);
        review.setFeedbackUser(order.getDriver());
        review.setRating(req.rating);
        review.setReviewText(req.reviewText);

        review = reviewRepo.save(review);
        return toDto(review);
    }


    @PostMapping("/foodOrder/{orderId}/customer")
    public ReviewDTO upsertCustomerReview(@PathVariable int orderId, @RequestBody PostReviewRequest req) {
        validateReq(req);

        FoodOrder order = foodOrderRepo.findById(orderId)
                .orElseThrow(() -> new RuntimeException("Order not found"));

        BasicUser author = basicUserRepo.findById(req.commentOwnerId)
                .orElseThrow(() -> new RuntimeException("Author not found"));

        if (order.getDriver() == null) throw new RuntimeException("Driver missing");
        if (order.getBuyer() == null) throw new RuntimeException("Buyer missing");

        if (order.getDriver().getId() != author.getId()) {
            throw new RuntimeException("Only assigned driver can review this customer");
        }

        Review review = reviewRepo.findByFoodOrderIdAndType(orderId, ReviewType.CUSTOMER)
                .orElse(new Review());

        review.setType(ReviewType.CUSTOMER);
        review.setFoodOrder(order);
        review.setCommentOwner(author);
        review.setFeedbackUser(order.getBuyer());
        review.setRating(req.rating);
        review.setReviewText(req.reviewText);

        review = reviewRepo.save(review);
        return toDto(review);
    }

    @GetMapping("/forUser/{userId}/{type}")
    public List<ReviewDTO> getReviewsForUser(@PathVariable int userId, @PathVariable ReviewType type) {
        return reviewRepo.findByFeedbackUserIdAndType(userId, type)
                .stream().map(this::toDto).collect(Collectors.toList());
    }

    private void validateReq(PostReviewRequest req) {
        if (req == null) throw new RuntimeException("Body missing");
        if (req.commentOwnerId <= 0) throw new RuntimeException("commentOwnerId missing");
        if (req.rating < 1 || req.rating > 5) throw new RuntimeException("rating must be 1..5");
        if (req.reviewText != null && req.reviewText.length() > 2000) {
            throw new RuntimeException("reviewText too long");
        }
    }

    private ReviewDTO toDto(Review r) {
        return new ReviewDTO(
                r.getId(),
                r.getRating(),
                r.getReviewText(),
                r.getType(),
                r.getCommentOwner().getId(),
                r.getFeedbackUser().getId(),
                r.getFoodOrder().getId()
        );
    }
}
