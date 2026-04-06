package com.financedashboard.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.financedashboard.model.Role;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class UpdateUserRequestDto {

    @Size(max = 200)
    private String name;

    @Email(message = "Email must be valid")
    @Size(max = 255)
    private String email;

    @Size(min = 8, max = 128, message = "Password must be between 8 and 128 characters")
    private String password;

    private Role role;

    @JsonProperty("isActive")
    private Boolean active;
}
