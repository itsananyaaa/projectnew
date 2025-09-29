package com.ty.spring.controller;

import com.ty.spring.entity.Task;
import com.ty.spring.entity.User;
import com.ty.spring.service.TaskService;
import com.ty.spring.service.UserService;
import jakarta.validation.Valid;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;

@Controller
@RequestMapping("/tasks")
public class TaskController {
    
    private final TaskService taskService;
    private final UserService userService;
    
    public TaskController(TaskService taskService, UserService userService) {
        this.taskService = taskService;
        this.userService = userService;
    }
    
    @GetMapping
    public String listTasks(@RequestParam(required = false) String filter,
                           @RequestParam(required = false) String search,
                           @RequestParam(required = false) String priority,
                           Authentication authentication,
                           Model model) {
        User user = userService.findByUsername(authentication.getName());
        List<Task> tasks;
        
        if (search != null && !search.isEmpty()) {
            tasks = taskService.searchTasks(user, search);
        } else if ("completed".equals(filter)) {
            tasks = taskService.getTasksByStatus(user, true);
        } else if ("pending".equals(filter)) {
            tasks = taskService.getTasksByStatus(user, false);
        } else if (priority != null && !priority.isEmpty()) {
            tasks = taskService.getTasksByPriority(user, Task.Priority.valueOf(priority));
        } else {
            tasks = taskService.getAllTasksByUser(user);
        }
        
        model.addAttribute("tasks", tasks);
        model.addAttribute("filter", filter);
        model.addAttribute("search", search);
        model.addAttribute("priority", priority);
        
        return "task-list";
    }
    
    @GetMapping("/new")
    public String newTaskForm(Model model) {
        model.addAttribute("task", new Task());
        model.addAttribute("priorities", Task.Priority.values());
        return "task-form";
    }
    
    @PostMapping
    public String createTask(@Valid @ModelAttribute Task task,
                            BindingResult result,
                            Authentication authentication,
                            RedirectAttributes redirectAttributes,
                            Model model) {
        if (result.hasErrors()) {
            model.addAttribute("priorities", Task.Priority.values());
            return "task-form";
        }
        
        User user = userService.findByUsername(authentication.getName());
        taskService.createTask(task, user);
        redirectAttributes.addFlashAttribute("success", "Task created successfully!");
        
        return "redirect:/tasks";
    }
    
    @GetMapping("/{id}")
    public String viewTask(@PathVariable Long id,
                          Authentication authentication,
                          Model model) {
        User user = userService.findByUsername(authentication.getName());
        Task task = taskService.getTaskById(id, user);
        
        model.addAttribute("task", task);
        return "task-detail";
    }
    
    @GetMapping("/{id}/edit")
    public String editTaskForm(@PathVariable Long id,
                              Authentication authentication,
                              Model model) {
        User user = userService.findByUsername(authentication.getName());
        Task task = taskService.getTaskById(id, user);
        
        model.addAttribute("task", task);
        model.addAttribute("priorities", Task.Priority.values());
        return "task-form";
    }
    
    @PostMapping("/{id}")
    public String updateTask(@PathVariable Long id,
                            @Valid @ModelAttribute Task task,
                            BindingResult result,
                            Authentication authentication,
                            RedirectAttributes redirectAttributes,
                            Model model) {
        if (result.hasErrors()) {
            task.setId(id);
            model.addAttribute("priorities", Task.Priority.values());
            return "task-form";
        }
        
        User user = userService.findByUsername(authentication.getName());
        taskService.updateTask(id, task, user);
        redirectAttributes.addFlashAttribute("success", "Task updated successfully!");
        
        return "redirect:/tasks";
    }
    
    @PostMapping("/{id}/toggle")
    public String toggleTaskStatus(@PathVariable Long id,
                                   Authentication authentication,
                                   RedirectAttributes redirectAttributes) {
        User user = userService.findByUsername(authentication.getName());
        Task task = taskService.getTaskById(id, user);
        task.setCompleted(!task.isCompleted());
        taskService.updateTask(id, task, user);
        
        redirectAttributes.addFlashAttribute("success", 
            task.isCompleted() ? "Task marked as completed!" : "Task marked as pending!");
        
        return "redirect:/tasks";
    }
}
