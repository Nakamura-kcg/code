package com.example;

import java.util.List;

public interface TaskRepository {
    void insert(Task task);
    List<Task> findAll();

    // Update
    void update(Task task);

    // Delete
    void deleteById(int id);
}