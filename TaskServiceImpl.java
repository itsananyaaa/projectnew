package com.ty.spring.service;

import com.ty.spring.entity.Task;
import com.ty.spring.entity.User;
import com.ty.spring.repository.TaskRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class TaskServiceImpl implements TaskService {
    
    private final TaskRepository taskRepository;
    
    public TaskServiceImpl(TaskRepository taskRepository) {
        this.taskRepository = taskRepository;
    }
    
    @Override
    @Transactional
    public Task createTask(Task task, User user) {
        task.setUser(user);
        return taskRepository.save(task);
    }
    
    @Override
    @Transactional
    public Task updateTask(Long id, Task updatedTask, User user) {
        Task task = getTaskById(id, user);
        task.setTaskName(updatedTask.getTaskName());
        task.setTaskDescription(updatedTask.getTaskDescription());
        task.setPriority(updatedTask.getPriority());
        task.setDeadline(updatedTask.getDeadline());
        task.setCompleted(updatedTask.isCompleted());
        return taskRepository.save(task);
    }
    
    @Override
    @Transactional(readOnly = true)
    public Task getTaskById(Long id, User user) {
        Task task = taskRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Task not found with id: " + id));
        
        if (!task.getUser().getId().equals(user.getId())) {
            throw new RuntimeException("Unauthorized access to task");
        }
        
        return task;
    }
    
    @Override
    @Transactional(readOnly = true)
    public List<Task> getAllTasksByUser(User user) {
        return taskRepository.findByUserOrderByDeadlineAsc(user);
    }
    
    @Override
    @Transactional(readOnly = true)
    public List<Task> getTasksByStatus(User user, boolean completed) {
        return taskRepository.findByUserAndCompletedOrderByDeadlineAsc(user, completed);
    }
    
    @Override
    @Transactional(readOnly = true)
    public List<Task> getTasksByPriority(User user, Task.Priority priority) {
        return taskRepository.findByUserAndPriorityOrderByDeadlineAsc(user, priority);
    }
    
    @Override
    @Transactional(readOnly = true)
    public List<Task> searchTasks(User user, String search) {
        return taskRepository.searchTasks(user, search);
    }
    
    @Override
    @Transactional(readOnly = true)
    public Map<String, Long> getDashboardStats(User user) {
        Map<String, Long> stats = new HashMap<>();
        stats.put("total", (long) taskRepository.findByUserOrderByDeadlineAsc(user).size());
        stats.put("pending", taskRepository.countByUserAndCompleted(user, false));
        stats.put("completed", taskRepository.countByUserAndCompleted(user, true));
        stats.put("overdue", taskRepository.countByUserAndDeadlineBeforeAndCompleted(
                user, LocalDate.now(), false));
        return stats;
    }
}