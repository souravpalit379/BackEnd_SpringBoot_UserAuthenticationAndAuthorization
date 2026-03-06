package com.kiranakart.userauthservice.pojos;

import com.kiranakart.userauthservice.models.User;

public class UserToken {
    private User user;
    private String token;

    public UserToken(User user,String token){
        this.user=user;
        this.token=token;

    }

    public User getUser() {
        return user;
    }

    public String getToken() {
        return token;
    }

 /*   public void setUser(User user) {
        this.user = user;
    }

    public void setToken(String token) {
        this.token = token;
    } */
}
