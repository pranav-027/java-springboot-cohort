package com.codingshuttle.securityApplication.dtos;

import com.codingshuttle.securityApplication.enums.Permission;
import com.codingshuttle.securityApplication.enums.Role;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Set;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UserInformationDto {

    private String name;
    private String email;
    private Set<Role> roles;
    private Set<Permission> permissions;

}
