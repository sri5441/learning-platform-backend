package com.example.online_platform.controller;

import com.example.online_platform.entity.CourseEntity;
import com.example.online_platform.entity.ReviewEntity;
import com.example.online_platform.entity.UserEntity;
import com.example.online_platform.repository.CourseRepository;
import com.example.online_platform.repository.EnrollmentRepository;
import com.example.online_platform.repository.ReviewRepository;
import com.example.online_platform.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@RestController
@RequestMapping("/api")
@CrossOrigin(origins = {"http://localhost:5173", "http://localhost:3000"})
public class ReviewController {

    @Autowired
    private ReviewRepository reviewRepository;

    @Autowired
    private CourseRepository courseRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private EnrollmentRepository enrollmentRepository;

    // Get all reviews for a course
    @GetMapping("/courses/{courseId}/reviews")
    public ResponseEntity<List<ReviewEntity>> getCourseReviews(@PathVariable Long courseId) {
        List<ReviewEntity> reviews = reviewRepository.findByCourseIdOrderByCreatedAtDesc(courseId);
        return ResponseEntity.ok(reviews);
    }

    // Get course rating stats


    // Add or update review (Students only, must be enrolled)
    @PostMapping("/courses/{courseId}/reviews")
    @PreAuthorize("hasRole('STUDENT')")
    public ResponseEntity<?> addOrUpdateReview(
            @PathVariable Long courseId,
            @RequestBody ReviewEntity reviewRequest) {

        // Get current user
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String userEmail = authentication.getName();
        UserEntity student = userRepository.findByEmail(userEmail)
                .orElseThrow(() -> new RuntimeException("User not found"));

        // Check if student is enrolled in the course
        boolean isEnrolled = enrollmentRepository.existsByCourseIdAndStudentId(courseId, student.getId());
        if (!isEnrolled) {
            return ResponseEntity.badRequest().body("You must be enrolled in this course to leave a review");
        }

        // Get course
        CourseEntity course = courseRepository.findById(courseId)
                .orElseThrow(() -> new RuntimeException("Course not found"));

        // Check if user already reviewed this course
        Optional<ReviewEntity> existingReview = reviewRepository.findByCourseIdAndStudentId(courseId, student.getId());

        ReviewEntity review;
        if (existingReview.isPresent()) {
            // Update existing review
            review = existingReview.get();
            review.setRating(reviewRequest.getRating());
            review.setComment(reviewRequest.getComment());
        } else {
            // Create new review
            review = new ReviewEntity();
            review.setRating(reviewRequest.getRating());
            review.setComment(reviewRequest.getComment());
            review.setCourse(course);
            review.setStudent(student);
        }

        ReviewEntity savedReview = reviewRepository.save(review);
        return ResponseEntity.ok(savedReview);
    }

    // Delete review
    @DeleteMapping("/reviews/{reviewId}")
    @PreAuthorize("hasRole('STUDENT') or hasRole('INSTRUCTOR')")
    public ResponseEntity<?> deleteReview(@PathVariable Long reviewId) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String userEmail = authentication.getName();
        UserEntity currentUser = userRepository.findByEmail(userEmail)
                .orElseThrow(() -> new RuntimeException("User not found"));

        ReviewEntity review = reviewRepository.findById(reviewId)
                .orElseThrow(() -> new RuntimeException("Review not found"));

        // Check if user is the review owner or instructor of the course
        boolean isOwner = review.getStudent().getId().equals(currentUser.getId());
        boolean isInstructor = review.getCourse().getInstructor().getId().equals(currentUser.getId());

        if (!isOwner && !isInstructor) {
            return ResponseEntity.status(403).body("You don't have permission to delete this review");
        }

        reviewRepository.deleteById(reviewId);
        return ResponseEntity.ok().build();
    }

    // Check if current user has reviewed a course
    @GetMapping("/courses/{courseId}/my-review")
    @PreAuthorize("hasRole('STUDENT')")
    public ResponseEntity<?> getMyReview(@PathVariable Long courseId) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String userEmail = authentication.getName();
        UserEntity student = userRepository.findByEmail(userEmail)
                .orElseThrow(() -> new RuntimeException("User not found"));

        Optional<ReviewEntity> review = reviewRepository.findByCourseIdAndStudentId(courseId, student.getId());

        if (review.isPresent()) {
            return ResponseEntity.ok(review.get());
        } else {
            return ResponseEntity.ok(null);
        }
    }
}
