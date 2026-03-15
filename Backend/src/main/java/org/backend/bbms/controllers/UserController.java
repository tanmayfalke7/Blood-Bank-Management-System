package org.backend.bbms.controllers;

import org.backend.bbms.DTO.LoginDTO;
import org.backend.bbms.entity.User;
import org.backend.bbms.services.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/auth")
public class UserController {
    @Autowired
    public UserService userService;
    @PostMapping("/registerUser")
    public ResponseEntity<?> registerUser(@RequestBody  User user){
        User savedUser = userService.register(user);
        return ResponseEntity.ok(savedUser);
    }

    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody LoginDTO loginDTO){
        String token = userService.login(
                loginDTO.getUsername(),
                loginDTO.getPassword()
        );

        return ResponseEntity.ok(token);
    }
}
