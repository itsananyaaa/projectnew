package com.ty.spring.controller;

import com.ty.spring.entity.User;
import com.ty.spring.service.UserService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
public class AuthController {

    @Autowired
    private UserService userService;

    // Display login page
    @GetMapping("/login")
    public String login(
            @RequestParam(value = "error", required = false) String error,
            @RequestParam(value = "logout", required = false) String logout,
            Model model) {

        if (error != null) {
            model.addAttribute("error", "Invalid username or password");
        }

        if (logout != null) {
            model.addAttribute("message", "You have been logged out successfully");
        }

        return "login"; // Thymeleaf login.html page
    }

    // Display signup page
    @GetMapping("/signup")
    public String signupForm(Model model) {
        model.addAttribute("user", new User());
        return "signup"; // Thymeleaf signup.html page
    }

    // Handle signup form submission
    @PostMapping("/signup")
    public String signupSubmit(
            @Valid @ModelAttribute("user") User user,
            BindingResult bindingResult,
            Model model) {

        // Validation errors
        if (bindingResult.hasErrors()) {
            return "signup";
        }

        // Check if username already exists
        if (userService.existsByUsername(user.getUsername())) {
            model.addAttribute("error", "Username already exists");
            return "signup";
        }

        // Save user (password will be hashed in service)
        userService.save(user);

        model.addAttribute("message", "Signup successful! Please login.");
        return "login";
    }
}
