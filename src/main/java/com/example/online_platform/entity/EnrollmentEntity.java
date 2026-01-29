package com.example.online_platform.entity;

import jakarta.persistence.*;
import lombok.Data;

import java.time.LocalDateTime;
@Entity
@Table(name="enrollment")
@Data
public class EnrollmentEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name="Student")
    private UserEntity student;

    @ManyToOne
    @JoinColumn(name="Course")
    private CourseEntity course;

    private LocalDateTime enrolledAt;

    private String status;

}
