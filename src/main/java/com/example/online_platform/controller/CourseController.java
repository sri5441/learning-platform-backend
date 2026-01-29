package com.example.online_platform.controller;

import com.example.online_platform.entity.CourseEntity;
import com.example.online_platform.entity.UserEntity;
import com.example.online_platform.repository.CourseRepository;
import com.example.online_platform.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/courses")
@CrossOrigin(originPatterns = "http://localhost:*")
public class CourseController {

    @Autowired
    private CourseRepository courseRepository;

    @Autowired
    private UserRepository userRepository;

    // Get all courses
    @GetMapping
    public List<CourseEntity> getAllCourses() {
        return courseRepository.findAll();
    }

    // Get course by ID
    @GetMapping("/{id}")
    public ResponseEntity<CourseEntity> getCourseById(@PathVariable Long id) {
        return courseRepository.findById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    // ✅ NEW: Get courses by instructor ID
    @GetMapping("/instructors/{instructorId}/courses")
    public ResponseEntity<List<CourseEntity>> getCoursesByInstructor(@PathVariable Long instructorId) {
        List<CourseEntity> courses = courseRepository.findByInstructorId(instructorId);
        return ResponseEntity.ok(courses);
    }

    // Create new course
    @PostMapping
    public ResponseEntity<?> createCourse(@RequestBody CourseEntity course) {
        try {
            Authentication auth = SecurityContextHolder.getContext().getAuthentication();
            String email = auth.getName();

            UserEntity instructor = userRepository.findByEmail(email)
                    .orElseThrow(() -> new RuntimeException("Instructor not found"));

            if (!instructor.getRole().equals("INSTRUCTOR")) {
                return ResponseEntity.badRequest().body("Only instructors can create courses");
            }

            course.setInstructor(instructor);
            CourseEntity savedCourse = courseRepository.save(course);
            return ResponseEntity.ok(savedCourse);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body("Error creating course: " + e.getMessage());
        }
    }

    // Update course
    @PutMapping("/{id}")
    public ResponseEntity<?> updateCourse(@PathVariable Long id, @RequestBody CourseEntity courseDetails) {
        return courseRepository.findById(id)
                .map(course -> {
                    course.setTitle(courseDetails.getTitle());
                    course.setDescription(courseDetails.getDescription());
                    course.setPrice(courseDetails.getPrice());
                    course.setThumbnail(courseDetails.getThumbnail());
                    CourseEntity updatedCourse = courseRepository.save(course);
                    return ResponseEntity.ok(updatedCourse);
                })
                .orElse(ResponseEntity.notFound().build());
    }

    // Delete course
    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteCourse(@PathVariable Long id) {
        return courseRepository.findById(id)
                .map(course -> {
                    courseRepository.delete(course);
                    return ResponseEntity.ok().body("Course deleted successfully");
                })
                .orElse(ResponseEntity.notFound().build());
    }

    // ✅ Search courses with filters
    @GetMapping("/search")
    public ResponseEntity<List<CourseEntity>> searchCourses(
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) Double minPrice,
            @RequestParam(required = false) Double maxPrice) {

        List<CourseEntity> courses;

        if (keyword != null && !keyword.isEmpty() && minPrice != null && maxPrice != null) {
            // Search with keyword AND price range
            courses = courseRepository.findByTitleContainingIgnoreCaseOrDescriptionContainingIgnoreCaseAndPriceBetween(
                    keyword, keyword, minPrice, maxPrice);
        } else if (keyword != null && !keyword.isEmpty()) {
            // Search by keyword only
            courses = courseRepository.findByTitleContainingIgnoreCaseOrDescriptionContainingIgnoreCase(
                    keyword, keyword);
        } else if (minPrice != null && maxPrice != null) {
            // Search by price range only
            courses = courseRepository.findByPriceBetween(minPrice, maxPrice);
        } else {
            // No filters - return all
            courses = courseRepository.findAll();
        }

        return ResponseEntity.ok(courses);
    }

    // ✅ Get rating statistics
    @GetMapping("/{courseId}/rating-stats")
    public ResponseEntity<Map<String, Object>> getRatingStats(@PathVariable Long courseId) {
        // This will be implemented when you add the review service
        // For now, return mock data
        return ResponseEntity.ok(Map.of(
                "averageRating", 0.0,
                "totalReviews", 0
        ));
    }
}
