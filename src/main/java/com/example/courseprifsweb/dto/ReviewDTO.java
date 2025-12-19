package com.example.courseprifsweb.dto;

import com.example.courseprifsweb.model.ReviewType;

public class ReviewDTO {
    public int id;
    public int rating;
    public String reviewText;
    public ReviewType type;

    public int commentOwnerId;
    public int feedbackUserId;
    public int foodOrderId;

    public ReviewDTO(int id, int rating, String reviewText, ReviewType type,
                     int commentOwnerId, int feedbackUserId, int foodOrderId) {
        this.id = id;
        this.rating = rating;
        this.reviewText = reviewText;
        this.type = type;
        this.commentOwnerId = commentOwnerId;
        this.feedbackUserId = feedbackUserId;
        this.foodOrderId = foodOrderId;
    }
}
