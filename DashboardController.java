package com.ty.spring.controller;

import com.ty.spring.entity.User;
import com.ty.spring.service.TaskService;
import com.ty.spring.service.UserService;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import java.util.Map;

@Controller
public class DashboardController {
    
    private final TaskService taskService;
    private final UserService userService;
    
    public DashboardController(TaskService taskService, UserService userService) {
        this.taskService = taskService;
        this.userService = userService;
    }
    
    @GetMapping({"/", "/dashboard"})
    public String dashboard(Authentication authentication, Model model) {
        User user = userService.findByUsername(authentication.getName());
        Map<String, Long> stats = taskService.getDashboardStats(user);
        
        model.addAttribute("username", user.getUsername());
        model.addAttribute("stats", stats);
        model.addAttribute("recentTasks", taskService.getAllTasksByUser(user).stream().limit(5).toList());
        
        return "dashboard";
    }
}