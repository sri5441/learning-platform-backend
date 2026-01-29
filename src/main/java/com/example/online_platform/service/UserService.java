package com.example.online_platform.service;

import com.example.online_platform.entity.UserEntity;
import com.example.online_platform.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.web.bind.annotation.PathVariable;

import java.util.List;
import java.util.Optional;

@Service
public class UserService {

    private final UserRepository userRepository;

    public  UserService(UserRepository userRepository){
        this.userRepository= userRepository;
    }

    public UserEntity createuser(UserEntity user){
        if(userRepository.existsByEmail(user.getEmail())){
            throw new RuntimeException("Email Already exsist");
        }
        return userRepository.save(user);
    }
    public List<UserEntity> getall(){
        return userRepository.findAll();
    }

    public Optional<UserEntity> getById(Long id){
        return userRepository.findById(id);
    }
    public UserEntity getbyemail(String email){
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("Email Not Found"));
    }
    public void deletebyid(Long id){
        if(!userRepository.existsById(id)){
            throw new RuntimeException("id not found");
        }
        else{
            userRepository.deleteById(id);
        }
    }
}
