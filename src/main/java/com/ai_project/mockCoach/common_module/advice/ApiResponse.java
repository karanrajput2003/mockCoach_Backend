package com.ai_project.mockCoach.common_module.advice;

import lombok.Data;

import java.time.LocalDateTime;

/** Standard envelope for every response: either {@code data} or {@code error} is set. */
@Data
public class ApiResponse<T> {

    private LocalDateTime timeStamp;
    private T data;
    private ApiError error;

    public ApiResponse() {
        this.timeStamp = LocalDateTime.now();
    }

    public static <T> ApiResponse<T> success(T data) {
        ApiResponse<T> response = new ApiResponse<>();
        response.setData(data);
        return response;
    }

    public static <T> ApiResponse<T> failure(ApiError error) {
        ApiResponse<T> response = new ApiResponse<>();
        response.setError(error);
        return response;
    }
}
