package com.vlr.auth;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;
import com.vlr.exception.GlobalExceptionHandler;
import org.springframework.context.annotation.Import;

@SpringBootApplication
@Import(GlobalExceptionHandler.class)
@EnableScheduling

public class AuthServiceApplication {

    public static void main(String[] args) {
        SpringApplication.run(
                AuthServiceApplication.class,
                args
        );
    }
}