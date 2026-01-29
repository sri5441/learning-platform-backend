package com.example.online_platform.controller;

import com.example.online_platform.entity.EnrollmentEntity;
import com.example.online_platform.service.EnrollmentService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/api/enrollments")

public class EnrollmentController {
    private final EnrollmentService enrollmentService;

    public EnrollmentController(EnrollmentService enrollmentService){
        this.enrollmentService=enrollmentService;
    }
    //@PostMapping → createEnrollment
    //
    //@GetMapping → getAllEnrollments
    //
    //@GetMapping("/{id}") → get by enrollment ID
    //
    //@GetMapping("/student/{studentId}") → getByUserId
    //
    //@DeleteMapping("/{id}") → deleteById

    @PostMapping
    @PreAuthorize("hasRole('STUDENT')")
    public ResponseEntity<EnrollmentEntity> createEnrollment( @RequestBody EnrollmentEntity enrollment){
        EnrollmentEntity enroll = enrollmentService.createEnrollment(enrollment);
        return ResponseEntity.ok(enroll);
    }

    @GetMapping
    public List<EnrollmentEntity> getAllEnrollments(){
        return enrollmentService.getAllEnrollments();
    }

    @GetMapping("/{id}")
    public ResponseEntity<EnrollmentEntity> getByEnrollmentId(@PathVariable Long id){
        Optional<EnrollmentEntity> enrollments = enrollmentService.getById(id);
        return enrollments.map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }
    @GetMapping("/student/{studentId}")
    public List<EnrollmentEntity> getByUserId(@PathVariable Long studentId){
        return enrollmentService.getByUserId(studentId);
    }
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteById(@PathVariable Long id){
        try{
            enrollmentService.deleteById(id);
            return ResponseEntity.noContent().build();
        } catch (RuntimeException e) {
            throw new RuntimeException("Id not found");
        }
    }
}
