package com.dyslexia.dyslexia.dto;

import com.dyslexia.dyslexia.enums.UserType;
import com.fasterxml.jackson.annotation.JsonAlias;
import com.fasterxml.jackson.annotation.JsonProperty;

public record DemoLoginRequestDto(
    @JsonProperty("userType")
    @JsonAlias({"user_type", "userType"})
    UserType userType
) {}
