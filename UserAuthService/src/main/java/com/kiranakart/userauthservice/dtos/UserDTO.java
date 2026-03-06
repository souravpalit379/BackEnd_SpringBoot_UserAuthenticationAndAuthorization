package com.kiranakart.userauthservice.dtos;

import com.kiranakart.userauthservice.models.Role;

import java.util.List;

public class UserDTO {
    private Long id;
    private String name;
    private String email;
    private List<Role> roles;

    public Long getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getEmail() {
        return email;
    }

    public List<Role> getRoles() {
        return roles;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public void setName(String name) {
        this.name = name;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public void setRoles(List<Role> roles) {
        this.roles = roles;
    }
}
