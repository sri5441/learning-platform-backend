package com.example.online_platform.controller;

import com.example.online_platform.entity.CourseEntity;
import com.example.online_platform.entity.ModuleEntity;
import com.example.online_platform.entity.VideoEntity;
import com.example.online_platform.repository.CourseRepository;
import com.example.online_platform.repository.ModuleRepository;
import com.example.online_platform.repository.VideoRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api")
@CrossOrigin(origins = {"http://localhost:5173", "http://localhost:3000"})
public class ModuleController {

    @Autowired
    private ModuleRepository moduleRepository;

    @Autowired
    private VideoRepository videoRepository;

    @Autowired
    private CourseRepository courseRepository;

    // Get all modules for a course
    @GetMapping("/courses/{courseId}/modules")
    public ResponseEntity<List<ModuleEntity>> getCourseModules(@PathVariable Long courseId) {
        List<ModuleEntity> modules = moduleRepository.findByCourseIdOrderByOrderIndexAsc(courseId);
        return ResponseEntity.ok(modules);
    }

    // Create module (Instructor only)
    @PostMapping("/courses/{courseId}/modules")
    @PreAuthorize("hasRole('INSTRUCTOR')")
    public ResponseEntity<ModuleEntity> createModule(
            @PathVariable Long courseId,
            @RequestBody ModuleEntity module) {

        CourseEntity course = courseRepository.findById(courseId)
                .orElseThrow(() -> new RuntimeException("Course not found"));

        module.setCourse(course);
        ModuleEntity savedModule = moduleRepository.save(module);
        return ResponseEntity.ok(savedModule);
    }

    // Update module
    @PutMapping("/modules/{moduleId}")
    @PreAuthorize("hasRole('INSTRUCTOR')")
    public ResponseEntity<ModuleEntity> updateModule(
            @PathVariable Long moduleId,
            @RequestBody ModuleEntity moduleDetails) {

        ModuleEntity module = moduleRepository.findById(moduleId)
                .orElseThrow(() -> new RuntimeException("Module not found"));

        module.setTitle(moduleDetails.getTitle());
        module.setDescription(moduleDetails.getDescription());
        module.setOrderIndex(moduleDetails.getOrderIndex());

        ModuleEntity updatedModule = moduleRepository.save(module);
        return ResponseEntity.ok(updatedModule);
    }

    // Delete module
    @DeleteMapping("/modules/{moduleId}")
    @PreAuthorize("hasRole('INSTRUCTOR')")
    public ResponseEntity<?> deleteModule(@PathVariable Long moduleId) {
        moduleRepository.deleteById(moduleId);
        return ResponseEntity.ok().build();
    }

    // Add video to module (Instructor only)
    @PostMapping("/modules/{moduleId}/videos")
    @PreAuthorize("hasRole('INSTRUCTOR')")
    public ResponseEntity<VideoEntity> addVideo(
            @PathVariable Long moduleId,
            @RequestBody VideoEntity video) {

        ModuleEntity module = moduleRepository.findById(moduleId)
                .orElseThrow(() -> new RuntimeException("Module not found"));

        video.setModule(module);
        VideoEntity savedVideo = videoRepository.save(video);
        return ResponseEntity.ok(savedVideo);
    }

    // Update video
    @PutMapping("/videos/{videoId}")
    @PreAuthorize("hasRole('INSTRUCTOR')")
    public ResponseEntity<VideoEntity> updateVideo(
            @PathVariable Long videoId,
            @RequestBody VideoEntity videoDetails) {

        VideoEntity video = videoRepository.findById(videoId)
                .orElseThrow(() -> new RuntimeException("Video not found"));

        video.setTitle(videoDetails.getTitle());
        video.setDescription(videoDetails.getDescription());
        video.setVideoUrl(videoDetails.getVideoUrl());
        video.setDuration(videoDetails.getDuration());
        video.setOrderIndex(videoDetails.getOrderIndex());

        VideoEntity updatedVideo = videoRepository.save(video);
        return ResponseEntity.ok(updatedVideo);
    }

    // Delete video
    @DeleteMapping("/videos/{videoId}")
    @PreAuthorize("hasRole('INSTRUCTOR')")
    public ResponseEntity<?> deleteVideo(@PathVariable Long videoId) {
        videoRepository.deleteById(videoId);
        return ResponseEntity.ok().build();
    }

    // Get all videos in a module
    @GetMapping("/modules/{moduleId}/videos")
    public ResponseEntity<List<VideoEntity>> getModuleVideos(@PathVariable Long moduleId) {
        List<VideoEntity> videos = videoRepository.findByModuleIdOrderByOrderIndexAsc(moduleId);
        return ResponseEntity.ok(videos);
    }
}
