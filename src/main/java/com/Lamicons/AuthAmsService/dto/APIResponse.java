package com.Lamicons.AuthAmsService.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class APIResponse<T> {

    private boolean success;
    private String message;
    private T data;
    private String apiPath;

    public static <T> APIResponse<T> success(T data, String message, String apiPath) {
        return APIResponse.<T>builder()
                .success(true)
                .message(message)
                .data(data)
                .apiPath(apiPath)
                .build();
    }

    public static <T> APIResponse<T> success(T data, String apiPath) {
        return success(data, "Operation completed successfully", apiPath);
    }

    public static <T> APIResponse<T> error(String message, String apiPath) {
        return APIResponse.<T>builder()
                .success(false)
                .message(message)
                .data(null)
                .apiPath(apiPath)
                .build();
    }
}