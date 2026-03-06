package com.kiranakart.userauthservice.controllers;

import com.kiranakart.userauthservice.dtos.LoginRequestDTO;
import com.kiranakart.userauthservice.dtos.SignUpRequestDTO;
import com.kiranakart.userauthservice.dtos.UserDTO;
import com.kiranakart.userauthservice.dtos.ValidateTokenDTO;
import com.kiranakart.userauthservice.models.User;
import com.kiranakart.userauthservice.pojos.UserToken;
import com.kiranakart.userauthservice.services.IAuthService;
import org.antlr.v4.runtime.misc.MultiMap;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.RequestEntity;
import org.springframework.http.ResponseEntity;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/auth")
public class AuthController{
    /*
    * bunch of api->1.sign up
    *  type: post
    *  request type:
    *     -name
    *     -email
    *     -password
    *  return  type
    *     -responseEntity
    *     -body:UserDto -name,email
    *     -200 if success else error
    *               2.login   --get
    * type:post because we are generating token and deleting if token expired
    * {user name: and password:}
    * return type->
    *   -response ,header
    *   -responseEntity<userDTO>
          -HEADER-jwt will be attached to headers
          -email ,name ,role
          *
          * when you use spring security by default all requests are blocked due to security filter
          * all requests should be authenticated to pass this security filter
          *
          * csrf-cross site request forgery
    *
    * */
    @Autowired //use autowire or constructor injection
    private IAuthService authService;
    @PostMapping("/signup")
    ResponseEntity<UserDTO> signup(@RequestBody SignUpRequestDTO signUpRequestDTO){
        try {
            User user = authService.signUp(signUpRequestDTO.getName(), signUpRequestDTO.getEmail(), signUpRequestDTO.getPassword());

            UserDTO userDTO = user.convertToUserDTO();
            return new ResponseEntity<>(userDTO, HttpStatus.CREATED);
        }
        catch(Exception ex){
            return null;
        }
    }
    @PostMapping("/login")
    ResponseEntity<UserDTO> login(@RequestBody LoginRequestDTO loginRequestDTO){
        try{
             UserToken userToken=authService.login(loginRequestDTO.getEmail(), loginRequestDTO.getPassword());

            //add token in headers and set haeders in response entity
            //multivaluemap->represent header and key name here should be key agains which we all add this token
            //the token i want to send to my client should be in the form of cookies
            LinkedMultiValueMap<String,String> headers =new LinkedMultiValueMap<>();//saame key with mul value
            headers.add(HttpHeaders.COOKIE,userToken.getToken());
            HttpHeaders httpHeaders=new HttpHeaders(headers);
            return new ResponseEntity<>(userToken.getUser().convertToUserDTO(),httpHeaders,HttpStatus.OK);
        }
        catch(Exception ex){
            System.out.println(ex.getMessage());
            return new ResponseEntity<>(HttpStatus.FORBIDDEN);
        }
      //write a controller advise to catch and  handle exception
    }
    @PostMapping("/validatetoken")
    public ResponseEntity<String> validateToken(@RequestBody ValidateTokenDTO validateTokenDTO){
        Boolean result=authService.validateToken(validateTokenDTO.getToken());
                if(result==false){
                    return new ResponseEntity<>("pls login again",HttpStatus.FORBIDDEN);
                }
                else {
                    return  new ResponseEntity<>("token is valid",HttpStatus.OK);
                }
    }
}
