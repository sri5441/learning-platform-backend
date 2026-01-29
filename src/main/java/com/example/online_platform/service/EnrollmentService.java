package com.example.online_platform.service;

import com.example.online_platform.entity.EnrollmentEntity;
import com.example.online_platform.entity.UserEntity;
import com.example.online_platform.entity.CourseEntity;
import com.example.online_platform.repository.EnrollmentRepository;
import com.example.online_platform.repository.UserRepository;
import com.example.online_platform.repository.CourseRepository;
import org.springframework.stereotype.Service;
import java.util.List;
import java.util.Optional;

@Service

public class EnrollmentService {
    private EnrollmentRepository enrollmentRepository;
    private CourseRepository courseRepository;
    private UserRepository userRepository;

    public EnrollmentService(EnrollmentRepository enrollmentRepository,CourseRepository courseRepository,UserRepository userRepository){
        this.enrollmentRepository=enrollmentRepository;
        this.courseRepository=courseRepository;
        this.userRepository=userRepository;
    }
    //createEnrollment() - check user + course exist
    //getAllEnrollments()
    //getByUserId()
    //getByCourseId()
    //deleteById()
    public EnrollmentEntity createEnrollment(EnrollmentEntity enrollment){
        Long userId = enrollment.getStudent().getId();

        UserEntity user = userRepository.findById(userId)
                .orElseThrow(() ->new RuntimeException("User Id not found"));
        enrollment.setStudent(user);

        Long courseId = enrollment.getCourse().getId();

        CourseEntity course=courseRepository.findById(courseId)
                .orElseThrow(()->new RuntimeException("Course not found"));
        enrollment.setCourse(course);

        return enrollmentRepository.save(enrollment);
    }
    public List<EnrollmentEntity> getAllEnrollments(){
        return enrollmentRepository.findAll();
    }
    public List<EnrollmentEntity> getByUserId(Long id){
        return enrollmentRepository.findByStudentId(id);
    }
    public List<EnrollmentEntity> getByCourseId(Long id){
        return enrollmentRepository.findByCourseId(id);
    }
    public void deleteById(Long id){
        if(!enrollmentRepository.existsById(id)){
            throw new RuntimeException("Enrollment not found with this "+id+" id");
        }
        else{
            enrollmentRepository.deleteById(id);
        }
    }
    public Optional<EnrollmentEntity> getById(Long id){
        return enrollmentRepository.findById(id);
    }

}
