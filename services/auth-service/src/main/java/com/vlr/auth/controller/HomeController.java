package com.vlr.auth.controller;

import com.vlr.payload.response.ApiResponse;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class HomeController {
    public HomeController() {
        super();
    }

    @GetMapping({"/"})
    public ApiResponse HomeController() {
        ApiResponse apiResponse = new ApiResponse("hey everything! in user service of Flight Ops services");
        return apiResponse;
    }
}
