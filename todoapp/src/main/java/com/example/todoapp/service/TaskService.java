package com.example.todoapp.service;

import com.example.todoapp.dao.TaskDao;
import com.example.todoapp.model.Task;

import java.util.List;

public class TaskService {
    private final TaskDao dao = new TaskDao();

    public List<Task> list() {
        return dao.listByCreatedDesc();
    }

    public Task create(Task t) {
        return dao.create(t);
    }

    public void update(Task t) {
        dao.update(t);
    }

    public void delete(long id) {
        dao.delete(id);
    }
}
