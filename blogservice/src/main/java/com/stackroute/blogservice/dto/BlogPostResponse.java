package com.stackroute.favoriteservice.dto;

import java.time.LocalDateTime;

/**
 * Standard API response wrapper for blog operations
 */
public class BlogPostResponse<T> {
    private boolean success;
    private String message;
    private T data;
    private LocalDateTime timestamp;

    public BlogPostResponse() {
        this.timestamp = LocalDateTime.now();
    }

    public BlogPostResponse(boolean success, String message, T data) {
        this.success = success;
        this.message = message;
        this.data = data;
        this.timestamp = LocalDateTime.now();
    }

    public static <T> BlogPostResponse<T> success(String message, T data) {
        return new BlogPostResponse<>(true, message, data);
    }

    public static <T> BlogPostResponse<T> success(T data) {
        return new BlogPostResponse<>(true, "Operation successful", data);
    }

    public static <T> BlogPostResponse<T> error(String message) {
        return new BlogPostResponse<>(false, message, null);
    }

    // Getters and Setters
    public boolean isSuccess() {
        return success;
    }

    public void setSuccess(boolean success) {
        this.success = success;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public T getData() {
        return data;
    }

    public void setData(T data) {
        this.data = data;
    }

    public LocalDateTime getTimestamp() {
        return timestamp;
    }

    public void setTimestamp(LocalDateTime timestamp) {
        this.timestamp = timestamp;
    }
}
