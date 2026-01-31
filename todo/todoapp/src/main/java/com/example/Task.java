package com.example;

public class Task {

    private int id;
    private String title;
    private String memo;
    private String status;      // "TODO" / "DONE"
    private String createdAt;
    private String updatedAt;

    public Task(int id, String title, String memo, String status,
                String createdAt, String updatedAt) {
        this.id = id;
        this.title = title;
        this.memo = memo;
        this.status = status;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
    }

    public Task(String title, String memo) {
        this(0, title, memo, "TODO", "", "");
    }

    public int getId() {
        return id;
    }

    public String getTitle() {
        return title;
    }

    public String getMemo() {
        return memo;
    }

    public String getStatus() {
        return status;
    }

    public String getCreatedAt() {
        return createdAt;
    }

    public String getUpdatedAt() {
        return updatedAt;
    }

    public void setId(int id) {
        this.id = id;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public void setMemo(String memo) {
        this.memo = memo;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public void setCreatedAt(String createdAt) {
        this.createdAt = createdAt;
    }

    public void setUpdatedAt(String updatedAt) {
        this.updatedAt = updatedAt;
    }
}
