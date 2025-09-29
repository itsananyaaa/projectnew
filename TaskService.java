package com.ty.spring.service;

import com.ty.spring.entity.Task;
import com.ty.spring.entity.User;

import java.util.List;
import java.util.Map;

public interface TaskService {
    Task createTask(Task task, User user);
    Task updateTask(Long id, Task task, User user);
    Task getTaskById(Long id, User user);
    List<Task> getAllTasksByUser(User user);
    List<Task> getTasksByStatus(User user, boolean completed);
    List<Task> getTasksByPriority(User user, Task.Priority priority);
    List<Task> searchTasks(User user, String search);
    Map<String, Long> getDashboardStats(User user);
}