package com.ty.spring.repository;

import com.ty.spring.entity.Task;
import com.ty.spring.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;

@Repository
public interface TaskRepository extends JpaRepository<Task, Long> {
    
    List<Task> findByUserOrderByDeadlineAsc(User user);
    
    List<Task> findByUserAndCompletedOrderByDeadlineAsc(User user, boolean completed);
    
    List<Task> findByUserAndPriorityOrderByDeadlineAsc(User user, Task.Priority priority);
    
    @Query("SELECT t FROM Task t WHERE t.user = :user AND " +
           "(LOWER(t.taskName) LIKE LOWER(CONCAT('%', :search, '%')) OR " +
           "LOWER(t.taskDescription) LIKE LOWER(CONCAT('%', :search, '%')))")
    List<Task> searchTasks(@Param("user") User user, @Param("search") String search);
    
    long countByUserAndCompleted(User user, boolean completed);
    
    long countByUserAndDeadlineBeforeAndCompleted(User user, LocalDate date, boolean completed);
}