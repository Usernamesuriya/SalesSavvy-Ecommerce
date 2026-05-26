package com.salessavvy.controllers;

import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.salessavvy.entities.User;
import com.salessavvy.services.UserService;

@RestController
@RequestMapping("api/users")
@CrossOrigin(origins = "http://localhost:5173")
public class UserController {
	
    private UserService userService;
    
    @Autowired
    public UserController(UserService userService) {
    	  this.userService = userService;
    }
    
    @PostMapping("/register")
    public ResponseEntity<?> registerUser(@RequestBody User user) {
    	try {
    	User registeredUser = userService.registerUser(user);
    		return ResponseEntity.ok(Map.of("message", "User registered successfully", "user", registeredUser));
    	}
    	catch(Exception e) {
    		return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
    	}
    }
}
