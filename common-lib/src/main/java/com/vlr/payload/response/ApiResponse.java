package com.vlr.payload.response;

import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;

@Data
@NoArgsConstructor
public class ApiResponse<T> {

    private boolean status;

    private int statusCode;

    private String message;

    private String title;

    private T data;

    private Instant timestamp;

    // Explicit all-arguments constructor
    public ApiResponse(
            boolean status,
            int statusCode,
            String message,
            String title,
            T data,
            Instant timestamp
    ) {
        this.status = status;
        this.statusCode = statusCode;
        this.message = message;
        this.title = title;
        this.data = data;
        this.timestamp = timestamp;
    }

    // Success response
    public static <T> ApiResponse<T> success(
            int statusCode,
            String message,
            String title,
            T data
    ) {

        return new ApiResponse<T>(
                true,
                statusCode,
                message,
                title,
                data,
                Instant.now()
        );
    }

    // Failure response
    public static <T> ApiResponse<T> failure(
            int statusCode,
            String message,
            String title
    ) {

        return new ApiResponse<T>(
                false,
                statusCode,
                message,
                title,
                null,
                Instant.now()
        );
    }
}