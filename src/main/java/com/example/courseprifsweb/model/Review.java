package com.example.courseprifsweb.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;

import java.io.Serializable;
import java.time.LocalDate;

@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
@Entity
@Table(uniqueConstraints = {
        @UniqueConstraint(name="uk_review_order_type", columnNames={"food_order_id", "type"})
})
public class Review implements Serializable {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int id;

    private int rating;

    @Column(length = 2000)
    private String reviewText;

    @CreationTimestamp
    @Column(updatable = false)
    private LocalDate dateCreated;

    @Enumerated(EnumType.STRING)
    private ReviewType type;

    @JsonIgnore
    @ManyToOne(optional = false)
    private BasicUser commentOwner; // kas rašo

    @JsonIgnore
    @ManyToOne(optional = false)
    private BasicUser feedbackUser; // kam rašo

    @JsonIgnore
    @ManyToOne(optional = false)
    @JoinColumn(name="food_order_id")
    private FoodOrder foodOrder;
}

