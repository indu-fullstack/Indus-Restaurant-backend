
package com.example.indus.Dto;

import lombok.Getter;
import lombok.Setter;
import lombok.NoArgsConstructor;

import com.fasterxml.jackson.annotation.JsonProperty;

@Getter
@Setter
@NoArgsConstructor
public class UserDto {

    private String name;

    private String email;

    @JsonProperty("phone")
    private String mobileNo;

    private String password;

    private String confirmPassword;
}
