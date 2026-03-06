package com.kiranakart.userauthservice.models;

import com.kiranakart.userauthservice.dtos.UserDTO;
import jakarta.persistence.Entity;
import jakarta.persistence.ManyToMany;

import java.util.List;

@Entity
public class User extends BaseModel{
    private String name;
    private String email;
    private String password;
    @ManyToMany
    private List<Role> roles;

    public String getName() {
        return name;
    }

    public String getEmail() {
        return email;
    }

    public String getPassword() {
        return password;
    }

    public List<Role> getRoles() {
        return roles;
    }

    public void setName(String name) {
        this.name = name;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public void setRoles(List<Role> roles) {
        this.roles = roles;
    }

    public UserDTO convertToUserDTO(){
        UserDTO userDTO=new UserDTO();
        userDTO.setId(this.getId());
        userDTO.setName(this.getName());
        userDTO.setEmail(this.getEmail());
        userDTO.setRoles(this.getRoles());

        return userDTO;
    }

    /*
    * List<Role> if role is enum than use @Enumerated but role isnt an enum and we need separate table for it
    *
    * cardinality-> user role
    *                1    m
    *               m      1   so m:m
    * */
}
