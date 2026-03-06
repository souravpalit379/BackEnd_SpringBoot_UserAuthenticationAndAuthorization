package com.kiranakart.userauthservice.services;

import com.kiranakart.userauthservice.models.User;
import com.kiranakart.userauthservice.pojos.UserToken;
import org.springframework.data.util.Pair;

public interface IAuthService {
    User signUp(String name, String email, String password);

     UserToken login(String email, String password);
     boolean validateToken(String token);
}
