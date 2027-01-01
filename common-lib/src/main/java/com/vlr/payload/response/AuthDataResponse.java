package com.vlr.payload.response;

public record AuthDataResponse(

        String jwt,

        UserResponse user

) {}