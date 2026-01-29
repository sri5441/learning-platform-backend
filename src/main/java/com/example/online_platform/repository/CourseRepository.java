package com.example.online_platform.repository;

import com.example.online_platform.entity.CourseEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface CourseRepository extends JpaRepository<CourseEntity, Long> {

    // ✅ ADD THIS METHOD
    List<CourseEntity> findByInstructorId(Long instructorId);

    // Your existing search methods
    List<CourseEntity> findByTitleContainingIgnoreCaseOrDescriptionContainingIgnoreCase(
            String titleKeyword, String descriptionKeyword
    );

    List<CourseEntity> findByPriceBetween(Double minPrice, Double maxPrice);

    List<CourseEntity> findByTitleContainingIgnoreCaseOrDescriptionContainingIgnoreCaseAndPriceBetween(
            String titleKeyword, String descriptionKeyword, Double minPrice, Double maxPrice
    );
}
