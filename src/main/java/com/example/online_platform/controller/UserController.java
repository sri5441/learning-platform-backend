package com.example.online_platform.controller;

import com.example.online_platform.entity.UserEntity;
import com.example.online_platform.service.UserService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/api/users")


public class UserController {
    private final UserService userService;

    public UserController(UserService userService){
        this.userService=userService;
    }

    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    public List<UserEntity> getAll(){
        return userService.getall();
    }
    @GetMapping("/{id}")
    public ResponseEntity<UserEntity> getById(@PathVariable Long id){
        Optional<UserEntity> user = userService.getById(id);
        return user.map(ResponseEntity::ok)
                    .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping
    public ResponseEntity<UserEntity> createUser(@RequestBody UserEntity user){
        UserEntity SavedUser = userService.createuser(user);
        return ResponseEntity.ok(SavedUser);
    }

    @GetMapping("/email/{email}")
    public ResponseEntity<UserEntity> getByemail(@RequestBody String email){
        try{
            UserEntity user = userService.getbyemail(email);
            return ResponseEntity.ok(user);
        } catch (RuntimeException e) {
            throw new RuntimeException("Email Not Found");
        }
    }
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteByid(@RequestBody Long id){
        try{
            userService.deletebyid(id);
            return ResponseEntity.noContent().build();
        } catch (RuntimeException e) {
            return ResponseEntity.notFound().build();
        }
    }

}
