package com.kiranakart.userauthservice.services;

import com.kiranakart.userauthservice.exceptions.IncorrectPasswordException;
import com.kiranakart.userauthservice.exceptions.UserAlreadyExistException;
import com.kiranakart.userauthservice.exceptions.UserNotRegisteredException;
import com.kiranakart.userauthservice.models.Role;
import com.kiranakart.userauthservice.models.Session;
import com.kiranakart.userauthservice.models.State;
import com.kiranakart.userauthservice.models.User;
import com.kiranakart.userauthservice.pojos.UserToken;
import com.kiranakart.userauthservice.repositories.RoleRepo;
import com.kiranakart.userauthservice.repositories.SessionRepo;
import com.kiranakart.userauthservice.repositories.UserRepo;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtParser;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.MacAlgorithm;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.util.Pair;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

import javax.crypto.MacSpi;
import javax.crypto.SecretKey;
import java.util.*;

@Service

public class AuthService implements IAuthService{
    @Autowired
    private UserRepo userRepo;

    @Autowired
    private RoleRepo roleRepo;

    @Autowired
    private BCryptPasswordEncoder bCryptPasswordEncoder;
    @Autowired
    private SessionRepo sessionRepo;
    @Autowired
    private SecretKey secretKey;
    /*
    encode(raw password) return encoded password
    128 bit random salt and cost factor
    cost factor =no of hashing round
    there is no decode method -> only encoding
    in login()-> i need to compare enteres password to hashed password
    matches(rawpassword,already encodedpassword)->return true/false;
    how it works?
    1.extracts salt and cost from encoded password 2.rehashes the input password with same salt and hash
    3.compare both the hashes ..//here salt is a random string
    * */
    @Override
    public User signUp(String name, String email, String password) {
        /*every email should be unique*/
        Optional<User> optionalUser=userRepo.findByEmail(email);
        if(optionalUser.isPresent()){
            throw new UserAlreadyExistException("please try with a diff email");
        }
        User user=new User();
        user.setEmail(email);
        user.setName(name);
        user.setPassword(bCryptPasswordEncoder.encode(password));
        user.setCreatedAt(new Date());
        user.setUpdatedAt(new Date());
        user.setState(State.ACTIVE);
        //BY DEFAULT USER ROLE IS DEFAULT
        Role role;
        Optional<Role> optionalRole=roleRepo.findByName("DEFAULT");
        if(optionalRole.isEmpty()){
            role=new Role();
            role.setRoleName("DEFAULT");
            role.setCreatedAt(new Date());
            role.setUpdatedAt(new Date());
            role.setState(State.ACTIVE);
            roleRepo.save(role);
        }
        else{
            role=optionalRole.get();
        }

        List<Role> roles=new ArrayList<>();
        roles.add(role);
        user.setRoles(roles);
        return userRepo.save(user);
    }

    @Override
    public UserToken /*Pair<User,String>*/ login(String email, String password) {
        Optional<User> optionalUser=userRepo.findByEmail(email);
        if(optionalUser.isEmpty()){
            throw new UserNotRegisteredException("please Register first");

        }
        User user=optionalUser.get();
        //password.equals(user.getPassword())
        if(bCryptPasswordEncoder.matches(password,user.getPassword())){
            //generate a token
            Map<String,Object> payload=new HashMap<>();
            Long nowInMillis=System.currentTimeMillis();//return timestamp in epoch
            payload.put("iat",nowInMillis);
            payload.put("exp",nowInMillis+1000000000);//100k millisecond
            payload.put("userId",optionalUser.get().getId());
            payload.put("iss","scaler");
            List<String> roleNames = user.getRoles()
                    .stream()
                    .map(Role::getRoleName)
                    .toList();
           /* payload.put("scope",roleNames);
            MacAlgorithm algorithm = Jwts.SIG.HS256;
            SecretKey secretKey=algorithm.key().build(); */

            String token=Jwts.builder().claims(payload).signWith(secretKey).compact();
            System.out.println(token.length());
            System.out.println(token);
            //creating nmew logged in session for the user
            Session session=new Session();
            session.setToken(token);
            session.setUser(user);
            session.setState(State.ACTIVE);
            sessionRepo.save(session);
            //when you send this token to resources server ,it should be able to self validate token
            //i want to persist all token that i am generating
            //ideally for storing token ,we should create a new table called session
            //session and cookies
            //session is used to store token in the backend
            //cookies are used to store token in the browser
            //now along with user i want to return a token
            //how can i return 2 things from this method
            return new UserToken(user,token);
        }
        else{
            throw new IncorrectPasswordException("pls enter a correct password");
        }
    }
    //store password in db in encrypted format
    //Bcrypt password encoder in java spring0
    /* LOGIN SHOULD GENERATE A jwt payload -contains user info client info and info about token
    * payload also called as claims
    * which ds can be used to represent a payload ->map<String,OBJECT>
      1.createdAt(iat)->issued at 2.expiry(exp) 3.userId(userid) 4.creator(iss)->issued by 5.scope(scope)
      *
      * generate signature->(header+payload,secret key)
      * header->algo secret key->need to figure out
    * */
    @Override
    public boolean validateToken(String token){
       /*MacAlgorithm algorithm=Jwts.SIG.HS256;
        SecretKey secretKey=algorithm.key().build();*/
        Optional<Session> optionalSession=sessionRepo.findByToken(token);
        if(optionalSession.isEmpty()){
            return false;
        }
        JwtParser jwtParser= Jwts.parser().verifyWith(secretKey).build();
        Claims claims=jwtParser.parseSignedClaims(token).getPayload();

        Long expiryTime=(Long)claims.get("exp");
        Long nowTimeInMillis=System.currentTimeMillis();

        if(nowTimeInMillis>expiryTime){
            Session session =optionalSession.get();
            session.setState(State.INACTIVE);
            sessionRepo.save(session);


            return false;
        }
        return true;

    }
}
