package com.buddy.devops;

public final class GreetingService {
    public String message(String name) {
        String trimmed = name == null ? "" : name.trim();
        if (trimmed.isEmpty()) return "Hello, DevOps Engineer!";
        if (trimmed.length() > 50) trimmed = trimmed.substring(0, 50);
        return "Hello, " + trimmed + "! Your Java app is running on Tomcat.";
    }
}
