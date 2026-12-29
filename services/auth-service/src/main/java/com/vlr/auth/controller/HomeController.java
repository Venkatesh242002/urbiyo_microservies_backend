package com.vlr.auth.controller;

import com.vlr.payload.response.ApiResponse;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class HomeController {

    @GetMapping
    public ApiResponse HomeController(){
        ApiResponse apiResponse = new ApiResponse("Hay everyone! i am user service of airline");
        return  apiResponse;
    }
}
