package com.example.todoapp.model;

public enum Status {
    TODO("未着手"),
    IN_PROGRESS("進行中"),
    DONE("完了");

    private final String label;

    Status(String label) {
        this.label = label;
    }

    public String label() {
        return label;
    }

    public static Status fromDb(String s) {
        if (s == null) return TODO;
        return switch (s) {
            case "todo", "TODO" -> TODO;
            case "in_progress", "IN_PROGRESS" -> IN_PROGRESS;
            case "done", "DONE" -> DONE;
            default -> TODO;
        };
    }

    public String toDb() {
        return switch (this) {
            case TODO -> "todo";
            case IN_PROGRESS -> "in_progress";
            case DONE -> "done";
        };
    }

    public Status next() {
        return switch (this) {
            case TODO -> IN_PROGRESS;
            case IN_PROGRESS -> DONE;
            case DONE -> TODO;
        };
    }
}
