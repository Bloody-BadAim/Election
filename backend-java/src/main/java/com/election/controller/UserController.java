package com.election.controller;
import com.election.model.User;
import com.election.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/users")
public class UserController {

    @Autowired
    private UserRepository userRepository;

    @PostMapping
    public ResponseEntity<User> createUser(@RequestBody User user) {
        User savedUser = userRepository.save(user);
        return ResponseEntity.ok(savedUser);
    }
}


//@RestController
//@RequestMapping("/users")
//public class UserController {
//    @Autowired
//    private UserRepository userRepository;
//
//    @PostMapping
//    public User createUser(@RequestBody User user) {
//        return userRepository.save(user);
//    }
//
//    @GetMapping
//    public List<User> getUsers() {
//        return userRepository.findAll();
//    }
//}

