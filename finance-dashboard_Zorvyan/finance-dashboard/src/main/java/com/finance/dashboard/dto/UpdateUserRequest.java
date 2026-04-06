package com.finance.dashboard.dto;

import com.finance.dashboard.entity.Role;
import lombok.Data;

@Data
public class UpdateUserRequest {
    private String name;
    private Role role;
    private Boolean active;
}
