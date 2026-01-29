package com.example.online_platform.service;

import com.example.online_platform.entity.CourseEntity;
import com.example.online_platform.entity.UserEntity;
import com.example.online_platform.repository.CourseRepository;
import com.example.online_platform.repository.UserRepository;
import org.springframework.stereotype.Service;
import java.util.List;
import java.util.Optional;



@Service
public class CourseService {
    private final CourseRepository courseRepository;
    private final UserRepository userRepository;

    public CourseService(CourseRepository courseRepository,UserRepository userRepository){
        this.courseRepository=courseRepository;
        this.userRepository=userRepository;
    }
    public CourseEntity createCourse(CourseEntity course){
       Long instructorid = course.getInstructor().getId();

       UserEntity Instructor =userRepository.findById(instructorid)
               .orElseThrow(() -> new RuntimeException("Instructor Not found with id"+instructorid));

       course.setInstructor(Instructor);
       return courseRepository.save(course);

    }
    public List<CourseEntity> getAll(){
        return courseRepository.findAll();
    }
    public Optional<CourseEntity> getBycourseid(Long id){
        return courseRepository.findById(id);
    }
    public List<CourseEntity> getByinstructorid(Long id){
        return courseRepository.findByInstructorId(id);
    }
    public void deletebyid(Long id){
       if(!courseRepository.existsById(id)){
           throw new RuntimeException("Course with given"+id+"not found");
       }
       else{
           courseRepository.deleteById(id);
       }
    }



}
