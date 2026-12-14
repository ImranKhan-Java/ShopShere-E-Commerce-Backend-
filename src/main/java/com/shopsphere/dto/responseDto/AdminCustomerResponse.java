package com.shopsphere.dto.responseDto;

import com.shopsphere.entity.Role;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class AdminCustomerResponse {

    private Long id;
    private String name;
    private String email;
    private Role role;
}