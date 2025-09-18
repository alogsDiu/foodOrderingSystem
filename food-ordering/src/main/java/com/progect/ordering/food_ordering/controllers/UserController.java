package com.progect.ordering.food_ordering.controllers;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import com.progect.ordering.food_ordering.models.User;
import com.progect.ordering.food_ordering.repos.UserRepository;

import lombok.AllArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;



@Controller
@AllArgsConstructor
public class UserController {
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    @GetMapping("/login")
    public String getMethodName() {
        return "login";
    }
    
    
    @PostMapping("/process_signup")
    public String processSignup(
        @RequestParam String username,
        @RequestParam String email, // Add the new email parameter
        @RequestParam String password
    ) {
        User user = new User();
        user.setUsername(username);
        user.setEmail(email);
        user.setPassword(passwordEncoder.encode(password));
        user.setEnabled(true);
        userRepository.save(user);

        return "redirect:/login";
    }
}
