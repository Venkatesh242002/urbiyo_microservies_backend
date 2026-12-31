package com.vlr.payload.response;

import com.vlr.payload.dto.UserResponse;

public record AuthDataResponse(

        String jwt,

        UserResponse user

) {}