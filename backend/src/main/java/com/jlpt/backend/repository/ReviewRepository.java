package com.jlpt.backend.repository;

import com.jlpt.backend.entity.Review;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface ReviewRepository extends JpaRepository<Review,Long> {
    Optional<Review> findByUserIdAndQuestionId(Long userId,Long questionId);
    List<Review> findByUserIdAndNextReviewDateLessThanEqual(Long userId, LocalDate date);
}
