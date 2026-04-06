package com.financedashboard.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.financedashboard.model.Role;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UserResponseDto {

    private Long id;
    private String name;
    private String email;
    private Role role;

    @JsonProperty("isActive")
    private boolean isActive;
}
