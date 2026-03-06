package com.kiranakart.userauthservice.models;

import jakarta.persistence.Entity;
import jakarta.persistence.ManyToMany;

import java.util.List;

@Entity
public class Role extends BaseModel{
    private String name;
    @ManyToMany(mappedBy = "roles")
    private List<User> users;

    public String getRoleName() {
        return name;
    }

    public List<User> getUsers() {
        return users;
    }

    public void setRoleName(String roleName) {
        this.name = name;
    }

    public void setUsers(List<User> users) {
        this.users = users;
    }
}
