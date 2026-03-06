package com.kiranakart.userauthservice.models;

import jakarta.persistence.Entity;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.ManyToOne;

@Entity
public class Session extends BaseModel{
    private String token;
    @ManyToOne
    private User user;

    //cardinality
    //session user
    //1        1
    //m        1--->m:1

    public String getToken() {
        return token;
    }

    public User getUser() {
        return user;
    }

    public void setToken(String token) {
        this.token = token;
    }

    public void setUser(User user) {
        this.user = user;
    }
}
