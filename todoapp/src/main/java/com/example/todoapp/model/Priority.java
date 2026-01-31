package com.example.todoapp.model;

public enum Priority {
    LOW("低"),
    MEDIUM("中"),
    HIGH("高");

    private final String label;

    Priority(String label) {
        this.label = label;
    }

    public String label() {
        return label;
    }

    public static Priority fromDb(String s) {
        if (s == null) return MEDIUM;
        return switch (s) {
            case "low", "LOW" -> LOW;
            case "medium", "MEDIUM" -> MEDIUM;
            case "high", "HIGH" -> HIGH;
            default -> MEDIUM;
        };
    }

    public String toDb() {
        return switch (this) {
            case LOW -> "low";
            case MEDIUM -> "medium";
            case HIGH -> "high";
        };
    }
}
