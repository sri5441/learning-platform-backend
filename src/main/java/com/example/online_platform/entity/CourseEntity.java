package com.example.online_platform.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import com.fasterxml.jackson.annotation.JsonManagedReference;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name="course")
@Getter
@Setter
public class CourseEntity {

    @Id
    @GeneratedValue(strategy=GenerationType.IDENTITY)
    private Long id;

    private String title;

    @Column(length = 1000)
    private String description;

    @Column(length = 500)
    private String videoUrl;

    @Column(length = 500)
    private String thumbnail;

    private double price;

    @ManyToOne
    @JoinColumn(name="instructor_id")
    private UserEntity instructor;

    // ✅ FEATURE 1: Course Modules & Videos
    @OneToMany(mappedBy = "course", cascade = CascadeType.ALL, orphanRemoval = true)
    @JsonManagedReference
    @OrderBy("orderIndex ASC")
    private List<ModuleEntity> modules = new ArrayList<>();

    // ✅ FEATURE 3: Reviews & Ratings
    @OneToMany(mappedBy = "course", cascade = CascadeType.ALL, orphanRemoval = true)
    @JsonManagedReference
    private List<ReviewEntity> reviews = new ArrayList<>();

    // ✅ Helper method: Calculate total videos across all modules
    public int getTotalVideos() {
        if (modules == null) return 0;
        return modules.stream()
                .mapToInt(m -> m.getVideos() != null ? m.getVideos().size() : 0)
                .sum();
    }

    // ✅ Helper method: Calculate average rating
    public Double getAverageRating() {
        if (reviews == null || reviews.isEmpty()) {
            return 0.0;
        }
        return reviews.stream()
                .mapToInt(ReviewEntity::getRating)
                .average()
                .orElse(0.0);
    }

    // ✅ Helper method: Get total number of reviews
    public Integer getTotalReviews() {
        return reviews != null ? reviews.size() : 0;
    }
}
